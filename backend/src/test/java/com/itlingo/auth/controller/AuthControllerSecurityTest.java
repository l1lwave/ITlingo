package com.itlingo.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.exception.TooManyRequestsException;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.SessionCookie;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.auth.service.AuthService;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Slice with the real security chain: limits, input validation and what errors disclose. The limiters live in
// the shared context, so every test uses its own client IP. The limits are the defaults of application.yml, set
// here so that a developer's backend/.env cannot change the result.
@WebMvcTest(controllers = AuthController.class, properties = {
        "security.rate-limit.login-per-ip-per-minute=10",
        "security.rate-limit.register-per-ip-per-minute=5",
        "security.rate-limit.google-exchange-per-ip-per-minute=10",
        "security.rate-limit.trusted-proxies=0"
})
@Import({SecurityConfig.class, SessionCookie.class})
class AuthControllerSecurityTest {

    private static final String LOGIN = "/api/auth/login";
    private static final String REGISTER = "/api/auth/register";
    private static final String EXCHANGE = "/api/auth/google/exchange";
    private static final String EMAIL = "ada@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private ResultActions send(String path, String ip, String body, String... forwardedFor) throws Exception {
        var request = post(URI.create(path)).contentType(MediaType.APPLICATION_JSON).content(body).with(r -> {
            r.setRemoteAddr(ip);
            return r;
        });
        for (String value : forwardedFor) {
            request.header("X-Forwarded-For", value);
        }
        return mockMvc.perform(request);
    }

    private static String login(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private static String register(String email, String password) {
        return "{\"name\":\"Ada\",\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    /** A valid email address of exactly {@code length} characters. */
    private static String emailOfLength(int length) {
        StringBuilder email = new StringBuilder("a@");
        while (length - email.length() > 60) {
            email.append("b".repeat(50)).append('.');
        }
        return email.append("c".repeat(length - email.length())).toString();
    }

    private static void expectTooManyRequests(ResultActions result) throws Exception {
        result.andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.error").value(TooManyRequestsException.MESSAGE));
    }

    // --- limits per IP ---

    @Test
    void eleventhLoginInAMinuteGets429EvenWithSpoofedForwardedForOrEncodedPath() throws Exception {
        for (int i = 0; i < 10; i++) {
            send(LOGIN, "203.0.113.10", login(EMAIL, "x"), "198.51.100." + i).andExpect(status().isOk());
        }
        expectTooManyRequests(send(LOGIN, "203.0.113.10", login(EMAIL, "x"), "198.51.100.99"));
        expectTooManyRequests(send("/api/auth/%6Cogin", "203.0.113.10", login(EMAIL, "x")));
        verify(authService, times(10)).login(any());

        send(LOGIN, "203.0.113.11", login(EMAIL, "x")).andExpect(status().isOk());
        send(REGISTER, "203.0.113.10", register(EMAIL, "password")).andExpect(status().isCreated());
    }

    @Test
    void sixthRegistrationInAMinuteGets429() throws Exception {
        for (int i = 0; i < 5; i++) {
            send(REGISTER, "203.0.113.20", register(EMAIL, "password")).andExpect(status().isCreated());
        }
        expectTooManyRequests(send(REGISTER, "203.0.113.20", register(EMAIL, "password")));
    }

    @Test
    void eleventhGoogleExchangeInAMinuteGets429() throws Exception {
        for (int i = 0; i < 10; i++) {
            send(EXCHANGE, "203.0.113.30", "{\"code\":\"abc\"}").andExpect(status().isOk());
        }
        expectTooManyRequests(send(EXCHANGE, "203.0.113.30", "{\"code\":\"abc\"}"));
    }

    @Test
    void accountLimitFromTheServiceGets429WithRetryAfter() throws Exception {
        when(authService.login(any())).thenThrow(new TooManyRequestsException(42));

        ResultActions result = send(LOGIN, "203.0.113.40", login(EMAIL, "x"));

        expectTooManyRequests(result);
        result.andExpect(header().string(HttpHeaders.RETRY_AFTER, "42"));
    }

    // --- validation ---

    @Test
    void registerPasswordNeedsEightCharactersAndAtMost72Bytes() throws Exception {
        send(REGISTER, "203.0.113.50", register(EMAIL, "1234567")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("password: must have at least 8 characters"));
        send(REGISTER, "203.0.113.50", register(EMAIL, "a".repeat(73))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("password: must be at most 72 bytes long"));
        // 37 Cyrillic letters are 74 bytes.
        send(REGISTER, "203.0.113.50", register(EMAIL, "\u0436".repeat(37))).andExpect(status().isBadRequest());
        verify(authService, never()).register(any());

        send(REGISTER, "203.0.113.51", register(EMAIL, "12345678")).andExpect(status().isCreated());
        send(REGISTER, "203.0.113.51", register(EMAIL, "\u0436".repeat(36))).andExpect(status().isCreated());
    }

    @Test
    void loginAcceptsOldShortAndLongPasswordsButNotMoreThan1024Characters() throws Exception {
        send(LOGIN, "203.0.113.60", login(EMAIL, "123456")).andExpect(status().isOk());
        send(LOGIN, "203.0.113.60", login(EMAIL, "a".repeat(1024))).andExpect(status().isOk());
        send(LOGIN, "203.0.113.60", login(EMAIL, "a".repeat(1025))).andExpect(status().isBadRequest());
    }

    @Test
    void emailLongerThan255CharactersIsRejected() throws Exception {
        send(LOGIN, "203.0.113.70", login(emailOfLength(255), "password")).andExpect(status().isOk());
        send(LOGIN, "203.0.113.70", login(emailOfLength(256), "password")).andExpect(status().isBadRequest());
        send(REGISTER, "203.0.113.70", register(emailOfLength(256), "password")).andExpect(status().isBadRequest());
    }

    // --- disclosure ---

    @Test
    void takenEmailGives409WithFixedText() throws Exception {
        when(authService.register(any())).thenThrow(new AccountConflictException(AccountConflictException.EMAIL_TAKEN));

        send(REGISTER, "203.0.113.80", register(EMAIL, "password"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("This email is already registered"));
    }

    @Test
    void validTokenOfDeletedUserIsTreatedLikeNoToken() throws Exception {
        when(jwtUtil.isTokenValid("stale")).thenReturn(true);
        when(jwtUtil.extractUserId("stale")).thenReturn("gone");
        when(userDetailsService.loadUserByUsername("gone")).thenThrow(new UsernameNotFoundException("User not found"));

        mockMvc.perform(get("/api/auth/me")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer stale"))
                .andExpect(status().isForbidden());
        verify(authService, never()).getProfile(anyString());
    }

    @Test
    void userDeletedDuringTheRequestIsTreatedLikeNoToken() throws Exception {
        when(jwtUtil.isTokenValid("valid")).thenReturn(true);
        when(jwtUtil.extractUserId("valid")).thenReturn("gone");
        when(userDetailsService.loadUserByUsername("gone"))
                .thenReturn(User.withUsername("gone").password("x").roles("USER").build());
        when(authService.getProfile("gone")).thenThrow(new UsernameNotFoundException("User not found"));

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer valid"))
                .andExpect(status().isForbidden());
    }
}
