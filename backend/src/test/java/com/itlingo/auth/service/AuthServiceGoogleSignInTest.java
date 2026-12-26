package com.itlingo.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.GoogleIdentity;
import com.itlingo.auth.dto.LoginRequest;
import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import com.itlingo.auth.security.GoogleLoginCodeStore;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.LoginAccountLimiter;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

// Account rules for Google sign-in (ADR 0009 decision 3, kept by ADR 0010) and the one-time code exchange.
class AuthServiceGoogleSignInTest {

    private static final String EMAIL = "ada@example.com";
    private static final String ACCENTED_EMAIL = "\u00e1da@example.com";
    private static final String GOOGLE_HASH = AuthService.GOOGLE_ACCOUNT_MARKER + "bcrypt-hash";

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private GoogleLoginCodeStore codeStore;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        codeStore = new GoogleLoginCodeStore();
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil, codeStore,
                new LoginAccountLimiter(20));
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("app-jwt");
    }

    private static User user(String id, String name, String email, String password) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        return user;
    }

    private void saveAssignsId(String id) {
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(id);
            return saved;
        });
    }

    @Test
    void existingGoogleAccountIsSignedInWithoutChanges() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("u-1", "Ada", EMAIL, GOOGLE_HASH)));

        AuthResponse response = authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada G"));

        assertThat(response).isEqualTo(new AuthResponse("app-jwt", "u-1", "Ada", EMAIL));
        verify(userRepository, never()).save(any());
    }

    @Test
    void passwordAccountWithSameEmailIsNotLinked() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("u-1", "Ada", EMAIL, "$2a$10$bcrypt")));

        assertThatThrownBy(() -> authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada")))
                .isInstanceOf(AccountConflictException.class)
                .hasMessage(AccountConflictException.PASSWORD_ACCOUNT_EXISTS);
        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void emailDifferingOnlyInCaseIsTheSameAccount() {
        when(userRepository.findByEmail("Ada@Example.com"))
                .thenReturn(Optional.of(user("u-1", "Ada", EMAIL, GOOGLE_HASH)));

        assertThat(authService.googleSignIn(new GoogleIdentity("Ada@Example.com", "Ada")).userId()).isEqualTo("u-1");
    }

    @Test
    void accountFoundOnlyBecauseTheCollationIgnoresAccentsIsRefused() {
        for (String storedPassword : new String[] {GOOGLE_HASH, "$2a$10$bcrypt"}) {
            when(userRepository.findByEmail(ACCENTED_EMAIL))
                    .thenReturn(Optional.of(user("u-1", "Ada", EMAIL, storedPassword)));

            assertAccentedSignInRefused();
        }
        verify(userRepository, never()).save(any());
    }

    @Test
    void accentVariantFoundAfterAConcurrentInsertIsRefused() {
        when(userRepository.findByEmail(ACCENTED_EMAIL))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user("u-winner", "Ada", EMAIL, GOOGLE_HASH)));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertAccentedSignInRefused();
    }

    private void assertAccentedSignInRefused() {
        assertThatThrownBy(() -> authService.googleSignIn(new GoogleIdentity(ACCENTED_EMAIL, "Ada")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid Google sign-in");
        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void newUserIsCreatedWithMarkerAndRandomPasswordHash() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("bcrypt-hash");
        saveAssignsId("u-new");

        AuthResponse response = authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada Lovelace"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Ada Lovelace");
        assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(captor.getValue().getPassword()).isEqualTo(GOOGLE_HASH);
        assertThat(response).isEqualTo(new AuthResponse("app-jwt", "u-new", "Ada Lovelace", EMAIL));

        // The raw random secret is long and never a guessable constant.
        ArgumentCaptor<String> secret = ArgumentCaptor.forClass(String.class);
        verify(passwordEncoder).encode(secret.capture());
        assertThat(secret.getValue()).hasSizeGreaterThanOrEqualTo(40);
    }

    @Test
    void randomSecretDiffersBetweenAccounts() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        saveAssignsId("id");

        authService.googleSignIn(new GoogleIdentity("a@example.com", "A"));
        authService.googleSignIn(new GoogleIdentity("b@example.com", "B"));

        ArgumentCaptor<String> secrets = ArgumentCaptor.forClass(String.class);
        verify(passwordEncoder, times(2)).encode(secrets.capture());
        assertThat(secrets.getAllValues().get(0)).isNotEqualTo(secrets.getAllValues().get(1));
    }

    @Test
    void missingNameFallsBackToEmailLocalPart() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        saveAssignsId("u-new");

        assertThat(authService.googleSignIn(new GoogleIdentity(EMAIL, null)).name()).isEqualTo("ada");
    }

    @Test
    void longNameIsTruncatedToColumnLength() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        saveAssignsId("u-new");

        assertThat(authService.googleSignIn(new GoogleIdentity(EMAIL, "x".repeat(150))).name()).hasSize(100);
    }

    @Test
    void concurrentFirstSignInFallsBackToTheWinningGoogleRow() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user("u-winner", "Ada", EMAIL, GOOGLE_HASH)));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada")).userId()).isEqualTo("u-winner");
    }

    @Test
    void concurrentPasswordRegistrationWinsAndIsNotLinked() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user("u-pw", "Ada", EMAIL, "$2a$10$bcrypt")));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada")))
                .isInstanceOf(AccountConflictException.class);
    }

    @Test
    void blankIdentityIsRejectedBeforeAnyLookup() {
        assertThatThrownBy(() -> authService.googleSignIn(new GoogleIdentity(" ", "Ada")))
                .isInstanceOf(BadCredentialsException.class);
        assertThatThrownBy(() -> authService.googleSignIn(null)).isInstanceOf(BadCredentialsException.class);
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void passwordLoginNeverSucceedsForGoogleAccount() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("u-1", "Ada", EMAIL, GOOGLE_HASH)));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest(EMAIL, "anything")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

    @Test
    void exchangeReturnsTheStoredSessionOnce() {
        AuthResponse stored = new AuthResponse("app-jwt", "u-1", "Ada", EMAIL);
        String code = codeStore.issue(stored);

        assertThat(authService.exchangeGoogleCode(code)).isEqualTo(stored);
        assertThatThrownBy(() -> authService.exchangeGoogleCode(code))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid or expired sign-in code");
    }

    @Test
    void exchangeRejectsUnknownCode() {
        assertThatThrownBy(() -> authService.exchangeGoogleCode("unknown"))
                .isInstanceOf(BadCredentialsException.class);
    }
}
