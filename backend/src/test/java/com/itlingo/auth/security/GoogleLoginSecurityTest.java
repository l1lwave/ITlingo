package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.itlingo.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

class GoogleLoginSecurityTest {

    private static final String REDIRECT = "http://localhost:5173/api/auth/oauth2/callback/google";
    private final FrontendOrigin frontend = new FrontendOrigin("http://localhost:5173");
    private final GoogleLoginSuccessHandler successHandler =
            new GoogleLoginSuccessHandler(mock(AuthService.class), new GoogleLoginCodeStore(), frontend);

    private GoogleLoginSecurity security(String id, String secret) {
        return new GoogleLoginSecurity(id, secret, REDIRECT, "openid, email ,profile", successHandler, frontend);
    }

    @Test
    void disabledWhenClientIdOrSecretIsEmpty() {
        assertThat(security("", "test-secret").isConfigured()).isFalse();
        assertThat(security("client", "").isConfigured()).isFalse();
        assertThat(security("client", "   ").isConfigured()).isFalse();
        assertThat(security(null, null).isConfigured()).isFalse();
    }

    @Test
    void configuredRegistrationUsesGoogleWithExplicitRedirectUriAndScopes() {
        GoogleLoginSecurity security = security("client-id.apps.googleusercontent.com", "test-only-value");

        assertThat(security.isConfigured()).isTrue();
        var registration = security.registration();
        assertThat(registration.getRegistrationId()).isEqualTo("google");
        assertThat(registration.getRedirectUri()).isEqualTo(REDIRECT);
        assertThat(registration.getScopes()).containsExactlyInAnyOrder("openid", "email", "profile");
        assertThat(registration.getAuthorizationGrantType()).isEqualTo(AuthorizationGrantType.AUTHORIZATION_CODE);
        assertThat(registration.getProviderDetails().getAuthorizationUri())
                .startsWith("https://accounts.google.com/");
    }
}
