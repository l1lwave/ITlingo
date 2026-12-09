package com.itlingo.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.exception.GoogleSignInUnavailableException;
import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import com.itlingo.auth.security.GoogleTokenVerifier;
import com.itlingo.auth.security.GoogleTokenVerifier.GoogleIdentity;
import com.itlingo.auth.security.JwtUtil;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceGoogleSignInTest {

    private static final String TOKEN = "google-id-token";
    private static final String EMAIL = "ada@example.com";

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private GoogleTokenVerifier googleTokenVerifier;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        googleTokenVerifier = mock(GoogleTokenVerifier.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil, googleTokenVerifier);
        when(googleTokenVerifier.isConfigured()).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("app-jwt");
    }

    private static User user(String id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword("hash");
        return user;
    }

    @Test
    void existingUserIsSignedInWithoutChanges() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.of(new GoogleIdentity(EMAIL, "Ada G")));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("u-1", "Ada", EMAIL)));

        AuthResponse response = authService.googleSignIn(TOKEN);

        assertThat(response).isEqualTo(new AuthResponse("app-jwt", "u-1", "Ada", EMAIL));
        verify(userRepository, never()).save(any());
    }

    @Test
    void newUserIsCreatedWithTokenNameAndRandomPasswordHash() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.of(new GoogleIdentity(EMAIL, "Ada Lovelace")));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId("u-new");
            return saved;
        });

        AuthResponse response = authService.googleSignIn(TOKEN);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Ada Lovelace");
        assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(captor.getValue().getPassword()).isEqualTo("bcrypt-hash");
        assertThat(response).isEqualTo(new AuthResponse("app-jwt", "u-new", "Ada Lovelace", EMAIL));

        // The raw random secret is long and never a guessable constant.
        ArgumentCaptor<String> secret = ArgumentCaptor.forClass(String.class);
        verify(passwordEncoder).encode(secret.capture());
        assertThat(secret.getValue()).hasSizeGreaterThanOrEqualTo(40);
    }

    @Test
    void randomSecretDiffersBetweenAccounts() {
        when(googleTokenVerifier.verify(anyString()))
                .thenReturn(Optional.of(new GoogleIdentity("a@example.com", "A")))
                .thenReturn(Optional.of(new GoogleIdentity("b@example.com", "B")));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId("id-" + saved.getEmail());
            return saved;
        });

        authService.googleSignIn("t1");
        authService.googleSignIn("t2");

        ArgumentCaptor<String> secrets = ArgumentCaptor.forClass(String.class);
        verify(passwordEncoder, org.mockito.Mockito.times(2)).encode(secrets.capture());
        assertThat(secrets.getAllValues().get(0)).isNotEqualTo(secrets.getAllValues().get(1));
    }

    @Test
    void missingNameFallsBackToEmailLocalPart() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.of(new GoogleIdentity(EMAIL, null)));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId("u-new");
            return saved;
        });

        assertThat(authService.googleSignIn(TOKEN).name()).isEqualTo("ada");
    }

    @Test
    void longNameIsTruncatedToColumnLength() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.of(new GoogleIdentity(EMAIL, "x".repeat(150))));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(authService.googleSignIn(TOKEN).name()).hasSize(100);
    }

    @Test
    void concurrentFirstSignInFallsBackToExistingRow() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.of(new GoogleIdentity(EMAIL, "Ada")));
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user("u-winner", "Ada", EMAIL)));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(authService.googleSignIn(TOKEN).userId()).isEqualTo("u-winner");
    }

    @Test
    void invalidTokenGivesGenericBadCredentials() {
        when(googleTokenVerifier.verify(TOKEN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.googleSignIn(TOKEN))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid Google sign-in");
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void notConfiguredGivesUnavailable() {
        when(googleTokenVerifier.isConfigured()).thenReturn(false);

        assertThatThrownBy(() -> authService.googleSignIn(TOKEN))
                .isInstanceOf(GoogleSignInUnavailableException.class);
        verify(googleTokenVerifier, never()).verify(anyString());
    }
}
