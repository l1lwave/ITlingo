package com.itlingo.auth.service;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.GoogleIdentity;
import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.dto.LoginRequest;
import com.itlingo.auth.dto.RegisterRequest;
import com.itlingo.auth.dto.UserResponse;
import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import com.itlingo.auth.security.GoogleLoginCodeStore;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.LoginAccountLimiter;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final GoogleLoginCodeStore googleLoginCodeStore;
    private final LoginAccountLimiter loginAccountLimiter;
    private final SecureRandom secureRandom = new SecureRandom();

    // Matches the users.name column length.
    private static final int MAX_NAME_LENGTH = 100;
    private static final String INVALID_GOOGLE_SIGN_IN = "Invalid Google sign-in";
    private static final String INVALID_CREDENTIALS = "Invalid credentials";
    private static final String INVALID_GOOGLE_CODE = "Invalid or expired sign-in code";

    /**
     * Hash of a discarded random password, checked when there is no password hash to check, so that the response
     * time does not tell whether an account exists. Must have the strength of {@code SecurityConfig}'s encoder.
     */
    static final String DUMMY_HASH = "$2a$10$A1VEU3P5wAvosh1b/7sXU.MLEWqb5Tc6.P0atofeu2E/pK9pkiHbK";

    /**
     * Prefix of the password column for accounts created by Google sign-in (their email was verified by
     * Google at creation). It marks the account without a schema change, and since the stored value is
     * not a BCrypt hash, password login can never succeed for it. Accounts created before this marker
     * existed are indistinguishable from password accounts and are treated as password accounts.
     * Same rule and marker as branch S1 (security hardening).
     */
    static final String GOOGLE_ACCOUNT_MARKER = "{google}";

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       GoogleLoginCodeStore googleLoginCodeStore, LoginAccountLimiter loginAccountLimiter) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.googleLoginCodeStore = googleLoginCodeStore;
        this.loginAccountLimiter = loginAccountLimiter;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AccountConflictException(AccountConflictException.EMAIL_TAKEN);
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // A concurrent registration of the same email won.
            throw new AccountConflictException(AccountConflictException.EMAIL_TAKEN);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        loginAccountLimiter.check(request.email());
        // MySQL's collation also ignores accents, so an accented spelling finds the plain email. Such a match is
        // not accepted: every spelling has its own attempt counter, which would multiply the limit per account.
        User user = userRepository.findByEmail(request.email())
                .filter(u -> hasEmail(u, request.email()))
                .orElse(null);

        boolean hasPassword = user != null && !isGoogleAccount(user);
        // Always exactly one BCrypt comparison, whatever the account is.
        boolean matches = passwordEncoder.matches(request.password(), hasPassword ? user.getPassword() : DUMMY_HASH);
        if (!hasPassword || !matches) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    /**
     * Signs in with an identity whose email Google verified (ADR 0010; the caller checks
     * {@code email_verified}): finds the user by email or creates one whose password column holds
     * {@link #GOOGLE_ACCOUNT_MARKER} plus a hash of a random secret, so password login can never succeed
     * for it.
     *
     * <p>An existing account is reused only if it was created by Google sign-in. An account created by
     * password registration is refused with {@link AccountConflictException}: its email was never verified,
     * so linking it would let whoever registered the email first (pre-hijacking) share the account with the
     * real owner.
     *
     * <p>Deliberately not {@code @Transactional}: {@code save} runs in its own transaction, so a unique-email
     * violation from a concurrent first sign-in surfaces here and is resolved by reading the winner's row.
     */
    public AuthResponse googleSignIn(GoogleIdentity identity) {
        if (identity == null || identity.email() == null || identity.email().isBlank()) {
            throw new BadCredentialsException(INVALID_GOOGLE_SIGN_IN);
        }
        User user = userRepository.findByEmail(identity.email())
                .orElseGet(() -> createGoogleUser(identity));
        // Covers both the first lookup and the re-read in createGoogleUser: the collation may have found the account
        // of another, similarly spelled email, which this identity does not own.
        if (!hasEmail(user, identity.email())) {
            throw new BadCredentialsException(INVALID_GOOGLE_SIGN_IN);
        }
        if (!isGoogleAccount(user)) {
            throw new AccountConflictException(AccountConflictException.PASSWORD_ACCOUNT_EXISTS);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail());
    }

    /** Redeems a one-time code from the Google callback; unknown, used and expired codes are all a 401. */
    public AuthResponse exchangeGoogleCode(String code) {
        return googleLoginCodeStore.redeem(code)
                .orElseThrow(() -> new BadCredentialsException(INVALID_GOOGLE_CODE));
    }

    private User createGoogleUser(GoogleIdentity identity) {
        User user = new User();
        user.setName(displayName(identity));
        user.setEmail(identity.email());
        user.setPassword(GOOGLE_ACCOUNT_MARKER + passwordEncoder.encode(randomSecret()));
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Another request created the same email first; the caller checks whether that row may be
            // used for Google sign-in (it may be a password registration).
            return userRepository.findByEmail(identity.email())
                    .orElseThrow(() -> new BadCredentialsException(INVALID_GOOGLE_SIGN_IN));
        }
    }

    /** Whether the account really has this email; the database lookup alone also ignores accents. */
    private static boolean hasEmail(User user, String email) {
        return LoginAccountLimiter.normalise(user.getEmail()).equals(LoginAccountLimiter.normalise(email));
    }

    private static boolean isGoogleAccount(User user) {
        String password = user.getPassword();
        return password != null && password.startsWith(GOOGLE_ACCOUNT_MARKER);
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
                // Deleted after the token was checked. Spring Security turns this AuthenticationException into
                // the same response as for a missing token.
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
