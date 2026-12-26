package com.itlingo.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.FrontendOrigin;
import com.itlingo.auth.security.GoogleLoginCodeStore;
import com.itlingo.auth.security.GoogleLoginSecurity;
import com.itlingo.auth.security.GoogleLoginSuccessHandler;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.SessionCookie;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.auth.service.AuthService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.util.UriComponentsBuilder;

// Slice with Google sign-in configured (fake client values; nothing is sent to Google): checks the start
// redirect, the callback failure path and that API calls are not redirected to Google.
@WebMvcTest(controllers = AuthController.class, properties = {
        "google.client-id=test-client.apps.googleusercontent.com",
        "google.client-secret=test-only-not-a-real-secret",
        "google.redirect-uri=http://localhost:5173/api/auth/oauth2/callback/google",
        "google.scope=openid,email,profile",
        // Non-default SPA origin: the failure redirect must be absolute and use it (G2).
        "app.frontend-url=https://app.example.test:8443"
})
@Import({SecurityConfig.class, GoogleLoginSecurity.class, GoogleLoginSuccessHandler.class, GoogleLoginCodeStore.class,
        FrontendOrigin.class, SessionCookie.class})
class GoogleLoginFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void startUrlRedirectsToGoogleWithStateNonceAndPkce() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/oauth2/google"))
                .andExpect(status().isFound())
                .andReturn();

        String location = result.getResponse().getRedirectedUrl();
        assertThat(location).startsWith("https://accounts.google.com/o/oauth2/v2/auth?");
        Map<String, String> query = UriComponentsBuilder.fromUriString(location).build(true)
                .getQueryParams().toSingleValueMap();
        assertThat(query).containsEntry("response_type", "code")
                .containsEntry("client_id", "test-client.apps.googleusercontent.com")
                .containsEntry("code_challenge_method", "S256")
                .containsKeys("state", "nonce", "code_challenge", "scope", "redirect_uri");
        assertThat(java.net.URLDecoder.decode(query.get("redirect_uri"), java.nio.charset.StandardCharsets.UTF_8))
                .isEqualTo("http://localhost:5173/api/auth/oauth2/callback/google");
        // The client secret never leaves the server in the browser redirect.
        assertThat(location).doesNotContain("test-only-not-a-real-secret");
        // The authorization request (state, nonce, PKCE verifier) waits in the session for the callback.
        assertThat(result.getRequest().getSession(false)).isNotNull();
    }

    @Test
    void callbackWithoutMatchingAuthorizationRequestRedirectsToLoginError() throws Exception {
        mockMvc.perform(get("/api/auth/oauth2/callback/google").param("code", "x").param("state", "forged"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("https://app.example.test:8443/login?error=google"));
    }

    @Test
    void cancelledSignInRedirectsToLoginError() throws Exception {
        mockMvc.perform(get("/api/auth/oauth2/callback/google").param("error", "access_denied").param("state", "s"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("https://app.example.test:8443/login?error=google"));
    }

    @Test
    void protectedApiWithoutTokenIsNotRedirectedToGoogle() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isForbidden());
    }

    @Test
    void springDoesNotServeItsOwnLoginPage() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isForbidden());
    }
}
