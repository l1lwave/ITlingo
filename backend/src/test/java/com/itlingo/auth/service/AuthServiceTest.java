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
import com.itlingo.auth.dto.LoginRequest;
import com.itlingo.auth.dto.RegisterRequest;
import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.exception.TooManyRequestsException;
import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import com.itlingo.auth.security.GoogleLoginCodeStore;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.LoginAccountLimiter;
import com.itlingo.auth.security.SecurityConfig;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

// Register, login and profile rules. Google sign-in is covered in AuthServiceGoogleSignInTest.
class AuthServiceTest {

    private static final String EMAIL = "ada@example.com";
    private static final int ATTEMPTS = 3;

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil, new GoogleLoginCodeStore(),
                new LoginAccountLimiter(ATTEMPTS));
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("app-jwt");
    }

    private static User user(String password) {
        User user = new User();
        user.setId("u-1");
        user.setName("Ada");
        user.setEmail(EMAIL);
        user.setPassword(password);
        return user;
    }

    private void assertLoginRejected(String email, String password) {
        assertThatThrownBy(() -> authService.login(new LoginRequest(email, password)))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");
        verify(jwtUtil, never()).generateToken(any(), anyString());
    }

    @Test
    void registerWithTakenEmailGivesConflictWithoutTheEmail() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Ada", EMAIL, "password")))
                .isInstanceOf(AccountConflictException.class)
                .hasMessage(AccountConflictException.EMAIL_TAKEN);
        verify(userRepository, never()).save(any());
    }

    @Test
    void concurrentRegistrationOfTheSameEmailGivesTheSameConflict() {
        when(userRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Ada", EMAIL, "password")))
                .isInstanceOf(AccountConflictException.class)
                .hasMessage(AccountConflictException.EMAIL_TAKEN);
    }

    @Test
    void loginWithCorrectPasswordReturnsToken() {
        when(userRepository.findByEmail("ADA@example.com")).thenReturn(Optional.of(user("bcrypt")));
        when(passwordEncoder.matches("password", "bcrypt")).thenReturn(true);

        assertThat(authService.login(new LoginRequest("ADA@example.com", "password")))
                .isEqualTo(new AuthResponse("app-jwt", "u-1", "Ada", EMAIL));
    }

    @Test
    void loginWithWrongPasswordIsRejected() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("bcrypt")));

        assertLoginRejected(EMAIL, "wrong");
        verify(passwordEncoder, times(1)).matches("wrong", "bcrypt");
    }

    @Test
    void unknownEmailIsRejectedAfterOneComparisonWithTheDummyHash() {
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertLoginRejected(EMAIL, "anything");
        verify(passwordEncoder, times(1)).matches("anything", AuthService.DUMMY_HASH);
    }

    @Test
    void googleAccountIsRejectedAfterOneComparisonWithTheDummyHash() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user(AuthService.GOOGLE_ACCOUNT_MARKER + "bcrypt")));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertLoginRejected(EMAIL, "anything");
        verify(passwordEncoder, times(1)).matches("anything", AuthService.DUMMY_HASH);
    }

    @Test
    void accountFoundOnlyBecauseTheCollationIgnoresAccentsIsNotUsed() {
        String accented = "\u00e1da@example.com";
        when(userRepository.findByEmail(accented)).thenReturn(Optional.of(user("bcrypt")));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertLoginRejected(accented, "password");
    }

    @Test
    void dummyHashHasTheStrengthOfTheRealEncoder() {
        PasswordEncoder real = new SecurityConfig(null, null, null, null, null).passwordEncoder();

        assertThat(AuthService.DUMMY_HASH).hasSize(60).startsWith(real.encode("x").substring(0, 7));
    }

    @Test
    void accountIsLimitedInTheSameWayWhetherItExistsOrNot() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user("bcrypt")));

        for (String email : new String[] {EMAIL, "nobody@example.com"}) {
            for (int i = 0; i < ATTEMPTS; i++) {
                assertLoginRejected(email, "wrong");
            }
            assertThatThrownBy(() -> authService.login(new LoginRequest(email, "wrong")))
                    .isInstanceOf(TooManyRequestsException.class)
                    .hasMessage(TooManyRequestsException.MESSAGE);
        }
        // The rejected attempts did no password work.
        verify(passwordEncoder, times(2 * ATTEMPTS)).matches(anyString(), anyString());
    }

    @Test
    void profileOfDeletedUserIsAnAuthenticationFailureWithoutTheId() {
        assertThatThrownBy(() -> authService.getProfile("gone"))
                .isInstanceOf(UsernameNotFoundException.class)
                .message().doesNotContain("gone");
    }
}
