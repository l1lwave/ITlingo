package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.GoogleIdentity;
import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.service.AuthService;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

// The OIDC user is built in memory, as Spring Security would after validating Google's ID token;
// no request reaches Google.
class GoogleLoginSuccessHandlerTest {

    // Non-default origin: proves the target comes from app.frontend-url and is not hardcoded.
    private static final String FRONTEND = "https://app.example.test:8443";
    private static final String FAILURE = FRONTEND + "/login?error=google";
    private static final String EMAIL = "ada@example.com";
    private static final AuthResponse SESSION = new AuthResponse("app-jwt", "u-1", "Ada Lovelace", EMAIL);

    private AuthService authService;
    private GoogleLoginCodeStore codeStore;
    private GoogleLoginSuccessHandler handler;
    private MockHttpServletRequest request;
    private MockHttpSession session;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        codeStore = new GoogleLoginCodeStore();
        handler = new GoogleLoginSuccessHandler(authService, codeStore, new FrontendOrigin(FRONTEND));
        request = new MockHttpServletRequest("GET", "/api/auth/oauth2/callback/google");
        session = new MockHttpSession();
        request.setSession(session);
        response = new MockHttpServletResponse();
    }

    private static Authentication oidc(Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", "google-sub-1");
        claims.put("iss", "https://accounts.google.com");
        claims.putAll(extraClaims);
        OidcIdToken idToken = new OidcIdToken("id-token-value", Instant.now(), Instant.now().plusSeconds(60), claims);
        DefaultOidcUser user = new DefaultOidcUser(List.of(new SimpleGrantedAuthority("OIDC_USER")), idToken);
        return new OAuth2AuthenticationToken(user, user.getAuthorities(), "google");
    }

    private static Map<String, Object> verified() {
        return Map.of("email", EMAIL, "email_verified", true, "name", "Ada Lovelace");
    }

    @Test
    void verifiedUserGetsOneTimeCodeRedirectThatRedeemsToTheJwt() throws Exception {
        when(authService.googleSignIn(new GoogleIdentity(EMAIL, "Ada Lovelace"))).thenReturn(SESSION);

        handler.onAuthenticationSuccess(request, response, oidc(verified()));

        String redirect = response.getRedirectedUrl();
        assertThat(redirect).startsWith(FRONTEND + "/login?code=").doesNotContain("app-jwt");
        String code = redirect.substring((FRONTEND + "/login?code=").length());
        assertThat(codeStore.redeem(code)).contains(SESSION);
        assertThat(session.isInvalid()).isTrue();
        assertThat(response.getHeader("Referrer-Policy")).isEqualTo("no-referrer");
    }

    @Test
    void unverifiedEmailIsRefused() throws Exception {
        handler.onAuthenticationSuccess(request, response,
                oidc(Map.of("email", EMAIL, "email_verified", false)));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
        verify(authService, never()).googleSignIn(any());
    }

    @Test
    void missingEmailVerifiedClaimIsRefused() throws Exception {
        handler.onAuthenticationSuccess(request, response, oidc(Map.of("email", EMAIL)));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
        verify(authService, never()).googleSignIn(any());
    }

    @Test
    void missingEmailIsRefused() throws Exception {
        handler.onAuthenticationSuccess(request, response, oidc(Map.of("email_verified", true)));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
        verify(authService, never()).googleSignIn(any());
    }

    @Test
    void nonOidcPrincipalIsRefused() throws Exception {
        handler.onAuthenticationSuccess(request, response, new TestingAuthenticationToken("someone", null));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
        verify(authService, never()).googleSignIn(any());
    }

    @Test
    void passwordAccountWithSameEmailIsNotLinked() throws Exception {
        when(authService.googleSignIn(any()))
                .thenThrow(new AccountConflictException(AccountConflictException.PASSWORD_ACCOUNT_EXISTS));

        handler.onAuthenticationSuccess(request, response, oidc(verified()));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
        assertThat(codeStore.pendingCount()).isZero();
    }

    @Test
    void unexpectedErrorEndsOnTheFailureRedirect() throws Exception {
        when(authService.googleSignIn(any())).thenThrow(new IllegalStateException("db down"));

        handler.onAuthenticationSuccess(request, response, oidc(verified()));

        assertThat(response.getRedirectedUrl()).isEqualTo(FAILURE);
    }

    @Test
    void verifiedIdentityTrimsEmailAndKeepsMissingNameNull() {
        assertThat(GoogleLoginSuccessHandler.verifiedIdentity(
                oidc(Map.of("email", " ada@example.com ", "email_verified", true))))
                .contains(new GoogleIdentity(EMAIL, null));
    }
}
