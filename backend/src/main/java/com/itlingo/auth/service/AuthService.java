package com.itlingo.auth.service;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.exception.GoogleSignInUnavailableException;
import com.itlingo.auth.dto.LoginRequest;
import com.itlingo.auth.dto.RegisterRequest;
import com.itlingo.auth.dto.UserResponse;
import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import com.itlingo.auth.security.GoogleTokenVerifier;
import com.itlingo.auth.security.GoogleTokenVerifier.GoogleIdentity;
import com.itlingo.auth.security.JwtUtil;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final SecureRandom secureRandom = new SecureRandom();

    // Matches the users.name column length.
    private static final int MAX_NAME_LENGTH = 100;
    private static final String INVALID_GOOGLE_TOKEN = "Invalid Google sign-in";

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       GoogleTokenVerifier googleTokenVerifier) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.googleTokenVerifier = googleTokenVerifier;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered: " + request.email());
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    /**
     * Signs in with a Google ID token (ADR 0009): finds the user by the verified email or creates one
     * with a random password hash nobody knows, so password login can never succeed for it.
     *
     * <p>Deliberately not {@code @Transactional}: {@code save} runs in its own transaction, so a unique-email
     * violation from a concurrent first sign-in surfaces here and is resolved by reading the winner's row.
     */
    public AuthResponse googleSignIn(String idToken) {
        if (!googleTokenVerifier.isConfigured()) {
            throw new GoogleSignInUnavailableException();
        }
        GoogleIdentity identity = googleTokenVerifier.verify(idToken)
                .orElseThrow(() -> new BadCredentialsException(INVALID_GOOGLE_TOKEN));

        User user = userRepository.findByEmail(identity.email())
                .orElseGet(() -> createGoogleUser(identity));

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    private User createGoogleUser(GoogleIdentity identity) {
        User user = new User();
        user.setName(displayName(identity));
        user.setEmail(identity.email());
        user.setPassword(passwordEncoder.encode(randomSecret()));
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Another request created the same email first; sign in as that user.
            return userRepository.findByEmail(identity.email())
                    .orElseThrow(() -> new BadCredentialsException(INVALID_GOOGLE_TOKEN));
        }
    }

    private static String displayName(GoogleIdentity identity) {
        String name = identity.name();
        if (name == null || name.isBlank()) {
            name = identity.email().substring(0, Math.max(1, identity.email().indexOf('@')));
        }
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }

    // 32 random bytes; never returned, logged or stored in plain text (only its BCrypt hash).
    private String randomSecret() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public UserResponse getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
