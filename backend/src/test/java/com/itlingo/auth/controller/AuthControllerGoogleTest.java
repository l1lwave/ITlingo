package com.itlingo.auth.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.SessionCookie;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Slice test with the real SecurityConfig and no Google login bean, which is the "not configured" setup:
// the start URL answers 503, and the exchange endpoint is public.
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, SessionCookie.class})
class AuthControllerGoogleTest {

    private static final String CODE = "AbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_abcde";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private static MockHttpServletRequestBuilder postExchange(String body) {
        return post("/api/auth/google/exchange").contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void startUrlAnswers503WhenGoogleIsNotConfigured() throws Exception {
        mockMvc.perform(get("/api/auth/oauth2/google"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("Google sign-in is not available"));
    }

    @Test
    void validCodeReturnsSameAuthResponseAsLoginWithoutAuthorizationHeader() throws Exception {
        when(authService.exchangeGoogleCode(CODE))
                .thenReturn(new AuthResponse("app-jwt", "u-1", "Ada", "ada@example.com"));

        mockMvc.perform(postExchange("{\"code\":\"" + CODE + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("app-jwt"))
                .andExpect(jsonPath("$.userId").value("u-1"))
                .andExpect(jsonPath("$.name").value("Ada"))
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void usedOrExpiredCodeReturns401WithGenericMessage() throws Exception {
        when(authService.exchangeGoogleCode(CODE))
                .thenThrow(new BadCredentialsException("Invalid or expired sign-in code"));

        mockMvc.perform(postExchange("{\"code\":\"" + CODE + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid or expired sign-in code"));
    }

    @Test
    void malformedCodeIsRejectedBeforeLookup() throws Exception {
        mockMvc.perform(postExchange("{\"code\":\"bad code<script>\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(postExchange("{\"code\":\"" + "a".repeat(65) + "\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(postExchange("{}")).andExpect(status().isBadRequest());

        verify(authService, never()).exchangeGoogleCode(anyString());
    }

    @Test
    void oldIdTokenEndpointIsGone() throws Exception {
        // Not public any more: without a JWT the request is refused before any handler runs.
        mockMvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON).content("{\"idToken\":\"x\"}"))
                .andExpect(status().isForbidden());
    }
}
