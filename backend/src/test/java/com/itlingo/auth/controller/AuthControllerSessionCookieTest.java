package com.itlingo.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.UserResponse;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.SessionCookie;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.auth.service.AuthService;
import jakarta.servlet.http.Cookie;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// ADR 0014 through the real security chain: the web app (X-ITlingo-Client: web) gets the JWT only in a cookie, all
// other clients get it only in the body. The values are set here so that backend/.env cannot change the result.
@WebMvcTest(controllers = AuthController.class, properties = {
        "security.session-cookie.secure=true",
        "jwt.expiration-ms=86400000",
        "cors.allowed-origin=http://localhost:5173",
        "security.rate-limit.login-per-ip-per-minute=100",
        "security.rate-limit.register-per-ip-per-minute=100",
        "security.rate-limit.google-exchange-per-ip-per-minute=100"
})
@Import({SecurityConfig.class, SessionCookie.class})
class AuthControllerSessionCookieTest {

    private static final String CLIENT = "X-ITlingo-Client";
    private static final String COOKIE = "itlingo_session";
    private static final String LOGOUT = "/api/auth/logout";
    private static final String BODY =
            "{\"name\":\"Ada\",\"email\":\"ada@example.com\",\"password\":\"password\",\"code\":\"abc\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private void givenSignInWorks() {
        AuthResponse session = new AuthResponse("app-jwt", "u-1", "Ada", "ada@example.com");
        when(authService.login(any())).thenReturn(session);
        when(authService.register(any())).thenReturn(session);
        when(authService.exchangeGoogleCode(anyString())).thenReturn(session);
    }

    /** A user whose token equals the user id. */
    private void givenUser(String id) {
        when(jwtUtil.isTokenValid(id)).thenReturn(true);
        when(jwtUtil.extractUserId(id)).thenReturn(id);
        when(userDetailsService.loadUserByUsername(id))
                .thenReturn(User.withUsername(id).password("x").roles("USER").build());
        when(authService.getProfile(id)).thenReturn(new UserResponse(id, "Ada", "ada@example.com", LocalDateTime.MIN));
    }

    private static MockHttpServletRequestBuilder signIn(String path) {
        return post(path).contentType(MediaType.APPLICATION_JSON).content(BODY);
    }

    private static Cookie session(String token) {
        return new Cookie(COOKIE, token);
    }

    // --- sign-in ---

    @ParameterizedTest
    @CsvSource({"/api/auth/login,200", "/api/auth/register,201", "/api/auth/google/exchange,200"})
    void webClientGetsTheTokenOnlyInTheCookie(String path, int expected) throws Exception {
        givenSignInWorks();

        mockMvc.perform(signIn(path).header(CLIENT, "web"))
                .andExpect(status().is(expected))
                .andExpect(cookie().value(COOKIE, "app-jwt"))
                .andExpect(cookie().httpOnly(COOKIE, true))
                .andExpect(cookie().secure(COOKIE, true))
                .andExpect(cookie().sameSite(COOKIE, "Strict"))
                .andExpect(cookie().path(COOKIE, "/api"))
                .andExpect(cookie().maxAge(COOKIE, 86400))
                .andExpect(content().json(
                        "{\"userId\":\"u-1\",\"name\":\"Ada\",\"email\":\"ada@example.com\"}", true));
    }

    @ParameterizedTest
    @CsvSource({"/api/auth/login,200", "/api/auth/register,201", "/api/auth/google/exchange,200"})
    void otherClientsGetTheTokenOnlyInTheBody(String path, int expected) throws Exception {
        givenSignInWorks();
        String body = "{\"token\":\"app-jwt\",\"userId\":\"u-1\",\"name\":\"Ada\",\"email\":\"ada@example.com\"}";

        mockMvc.perform(signIn(path))
                .andExpect(status().is(expected))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
                .andExpect(content().json(body, true));
        mockMvc.perform(signIn(path).header(CLIENT, "ios"))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
                .andExpect(content().json(body, true));
    }

    // --- which credentials count ---

    @Test
    void cookieAuthenticatesASafeRequestEvenWithoutTheClientHeader() throws Exception {
        givenUser("user-a");

        mockMvc.perform(get("/api/auth/me").cookie(session("user-a")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("user-a"));
    }

    @Test
    void invalidCookieIsTreatedLikeNoSession() throws Exception {
        mockMvc.perform(get("/api/auth/me").cookie(session("expired"))).andExpect(status().isForbidden());

        // It must not block signing in again.
        givenSignInWorks();
        mockMvc.perform(signIn("/api/auth/login").header(CLIENT, "web").cookie(session("expired")))
                .andExpect(status().isOk());
    }

    @Test
    void authorizationHeaderWinsOverTheCookie() throws Exception {
        givenUser("user-a");
        givenUser("user-b");

        mockMvc.perform(get("/api/auth/me").cookie(session("user-a")).header(HttpHeaders.AUTHORIZATION, "Bearer user-b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("user-b"));
    }

    @ParameterizedTest
    @CsvSource({"Bearer expired", "Basic abc", "user-a", "''"})
    void badAuthorizationHeaderDoesNotFallBackToTheCookie(String authorization) throws Exception {
        givenUser("user-a");

        mockMvc.perform(get("/api/auth/me").cookie(session("user-a")).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isForbidden());
        verify(authService, never()).getProfile(anyString());
    }

    // --- CSRF ---

    @Test
    void unsafeRequestWithTheCookieNeedsTheClientHeader() throws Exception {
        givenUser("user-a");
        givenSignInWorks();

        mockMvc.perform(signIn("/api/auth/login").cookie(session("user-a"))).andExpect(status().isForbidden());
        mockMvc.perform(signIn("/api/auth/login").cookie(session("user-a")).header(CLIENT, "other"))
                .andExpect(status().isForbidden());
        verify(authService, never()).login(any());

        mockMvc.perform(signIn("/api/auth/login").cookie(session("user-a")).header(CLIENT, "web"))
                .andExpect(status().isOk());
    }

    @Test
    void unsafeRequestWithTheAuthorizationHeaderNeedsNothingExtra() throws Exception {
        givenUser("user-a");
        givenSignInWorks();

        mockMvc.perform(signIn("/api/auth/login").header(HttpHeaders.AUTHORIZATION, "Bearer user-a"))
                .andExpect(status().isOk());
    }

    @Test
    void corsAllowsTheClientHeaderOnlyForTheConfiguredOriginAndNeverCredentials() throws Exception {
        mockMvc.perform(preflight("http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, CLIENT))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
        mockMvc.perform(preflight("https://evil.example")).andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder preflight(String origin) {
        return options("/api/answers").header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, CLIENT);
    }

    // --- logout ---

    @Test
    void logoutClearsTheCookieWithOrWithoutASession() throws Exception {
        givenUser("user-a");

        for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[] {
                post(LOGOUT), post(LOGOUT).cookie(session("expired")), post(LOGOUT).cookie(session("user-a"))}) {
            mockMvc.perform(request.header(CLIENT, "web"))
                    .andExpect(status().isNoContent())
                    .andExpect(cookie().value(COOKIE, ""))
                    .andExpect(cookie().maxAge(COOKIE, 0))
                    .andExpect(cookie().httpOnly(COOKIE, true))
                    .andExpect(cookie().secure(COOKIE, true))
                    .andExpect(cookie().sameSite(COOKIE, "Strict"))
                    .andExpect(cookie().path(COOKIE, "/api"));
        }
    }

    @Test
    void logoutWithoutTheClientHeaderIsRefused() throws Exception {
        givenUser("user-a");

        mockMvc.perform(post(LOGOUT)).andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
        mockMvc.perform(post(LOGOUT).cookie(session("user-a"))).andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
    }
}
