package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

class GoogleLoginFailureHandlerTest {

    // Non-default origin: proves the target comes from app.frontend-url and is not hardcoded.
    private static final String FRONTEND = "https://app.example.test:8443";
    private final GoogleLoginFailureHandler handler = new GoogleLoginFailureHandler(new FrontendOrigin(FRONTEND));

    @Test
    void oauthErrorRedirectsToLoginWithoutDetailsAndEndsSession() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/oauth2/callback/google");
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(request, response, new OAuth2AuthenticationException(
                new OAuth2Error("access_denied", "secret-looking detail", null)));

        assertThat(response.getRedirectedUrl()).isEqualTo(FRONTEND + "/login?error=google");
        assertThat(response.getContentAsString()).isEmpty();
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void otherAuthenticationErrorsRedirectTheSameWay() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/oauth2/callback/google");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(request, response, new BadCredentialsException("x"));

        assertThat(response.getRedirectedUrl()).isEqualTo(FRONTEND + "/login?error=google");
    }
}
