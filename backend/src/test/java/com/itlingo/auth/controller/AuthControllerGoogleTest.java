package com.itlingo.auth.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.exception.GoogleSignInUnavailableException;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Slice test with the real SecurityConfig: proves the endpoint is public, and checks the status codes
// and that error bodies never echo the token.
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerGoogleTest {

    private static final String TOKEN = "eyJhbGciOiJSUzI1NiJ9.payload.signature";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    private static MockHttpServletRequestBuilder postGoogle(String body) {
        return post("/api/auth/google").contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void validTokenReturnsSameAuthResponseAsLoginWithoutAuthorizationHeader() throws Exception {
        when(authService.googleSignIn(TOKEN))
                .thenReturn(new AuthResponse("app-jwt", "u-1", "Ada", "ada@example.com"));

        mockMvc.perform(postGoogle("{\"idToken\":\"" + TOKEN + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("app-jwt"))
                .andExpect(jsonPath("$.userId").value("u-1"))
                .andExpect(jsonPath("$.name").value("Ada"))
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void invalidTokenReturns401WithGenericMessage() throws Exception {
        when(authService.googleSignIn(TOKEN)).thenThrow(new BadCredentialsException("Invalid Google sign-in"));

        mockMvc.perform(postGoogle("{\"idToken\":\"" + TOKEN + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid Google sign-in"));
    }

    @Test
    void notConfiguredReturns503() throws Exception {
        when(authService.googleSignIn(TOKEN)).thenThrow(new GoogleSignInUnavailableException());

        mockMvc.perform(postGoogle("{\"idToken\":\"" + TOKEN + "\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("Google sign-in is not available"));
    }

    @Test
    void blankTokenReturns400AndServiceIsNotCalled() throws Exception {
        mockMvc.perform(postGoogle("{\"idToken\":\"  \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(postGoogle("{}"))
                .andExpect(status().isBadRequest());

        verify(authService, never()).googleSignIn(anyString());
    }

    @Test
    void oversizedTokenReturns400() throws Exception {
        mockMvc.perform(postGoogle("{\"idToken\":\"" + "a".repeat(5000) + "\"}"))
                .andExpect(status().isBadRequest());

        verify(authService, never()).googleSignIn(anyString());
    }
}
