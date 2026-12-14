package com.itlingo.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.stereotype.Component;

/**
 * Google sign-in through Spring Security's server-side OAuth2/OIDC login (ADR 0010).
 *
 * <ul>
 *   <li>Start: {@code GET /api/auth/oauth2/google} redirects to Google with {@code state}, an OIDC
 *       {@code nonce} and PKCE.</li>
 *   <li>Callback: {@code /api/auth/oauth2/callback/google}; the redirect URI sent to Google is the configured
 *       {@code google.redirect-uri}, not derived from the request, because the browser reaches the backend
 *       through the Vite proxy.</li>
 * </ul>
 *
 * <p>The client registration is built here rather than with {@code spring.security.oauth2.client.*}
 * properties: Spring Boot refuses to start with an empty client ID there, and the app must start (with
 * Google sign-in off) when {@code GOOGLE_CLIENT_ID} or {@code GOOGLE_CLIENT_SECRET} is not set. In that
 * case no OAuth2 filter is installed and the start URL reaches {@code AuthController}, which answers 503.
 */
@Component
public class GoogleLoginSecurity {

    public static final String AUTHORIZATION_BASE_URI = "/api/auth/oauth2";
    public static final String CALLBACK_BASE_URI = "/api/auth/oauth2/callback/*";
    static final String REGISTRATION_ID = "google";

    private static final Logger log = LoggerFactory.getLogger(GoogleLoginSecurity.class);

    /** Null when Google sign-in is not configured. */
    private final ClientRegistration registration;
    private final GoogleLoginSuccessHandler successHandler;
    private final GoogleLoginFailureHandler failureHandler;

    public GoogleLoginSecurity(@Value("${google.client-id:}") String clientId,
                               @Value("${google.client-secret:}") String clientSecret,
                               @Value("${google.redirect-uri:}") String redirectUri,
                               @Value("${google.scope:openid,email,profile}") String scope,
                               GoogleLoginSuccessHandler successHandler,
                               FrontendOrigin frontend) {
        this.successHandler = successHandler;
        this.failureHandler = new GoogleLoginFailureHandler(frontend);
        this.registration = isBlank(clientId) || isBlank(clientSecret) || isBlank(redirectUri)
                ? null
                : CommonOAuth2Provider.GOOGLE.getBuilder(REGISTRATION_ID)
                        .clientId(clientId.trim())
                        .clientSecret(clientSecret.trim())
                        .redirectUri(redirectUri.trim())
                        .scope(Arrays.stream(scope.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList())
                        .build();
        // Never log the values themselves; only whether sign-in is on.
        log.info(isConfigured()
                ? "Google sign-in is enabled"
                : "Google sign-in is disabled: GOOGLE_CLIENT_ID or GOOGLE_CLIENT_SECRET is not set");
    }

    public boolean isConfigured() {
        return registration != null;
    }

    ClientRegistration registration() {
        return registration;
    }

    /** Adds OAuth2 login to the filter chain when configured; does nothing otherwise. */
    public void apply(HttpSecurity http) throws Exception {
        if (!isConfigured()) {
            return;
        }
        ClientRegistrationRepository clients = new InMemoryClientRegistrationRepository(registration);
        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(clients, AUTHORIZATION_BASE_URI);
        // Spring Security 6.2 adds PKCE only for public clients; this is a confidential client, so it is
        // switched on explicitly (ADR 0010 decision 6). state and the OIDC nonce are added by the resolver.
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
        http.oauth2Login(oauth -> oauth
                .clientRegistrationRepository(clients)
                .authorizedClientRepository(new DiscardingAuthorizedClientRepository())
                .authorizationEndpoint(a -> a.baseUri(AUTHORIZATION_BASE_URI).authorizationRequestResolver(resolver))
                .redirectionEndpoint(r -> r.baseUri(CALLBACK_BASE_URI))
                // The SPA owns /login; this also stops Spring from generating its own login page.
                .loginPage("/login")
                .successHandler(successHandler)
                .failureHandler(failureHandler));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * The app only needs the identity, not Google API access: Google's access and refresh tokens are dropped
     * instead of being kept in memory or in the session.
     */
    static final class DiscardingAuthorizedClientRepository implements OAuth2AuthorizedClientRepository {

        @Override
        public <T extends OAuth2AuthorizedClient> T loadAuthorizedClient(String clientRegistrationId,
                                                                          Authentication principal,
                                                                          HttpServletRequest request) {
            return null;
        }

        @Override
        public void saveAuthorizedClient(OAuth2AuthorizedClient authorizedClient, Authentication principal,
                                         HttpServletRequest request, HttpServletResponse response) {
            // Intentionally not stored.
        }

        @Override
        public void removeAuthorizedClient(String clientRegistrationId, Authentication principal,
                                           HttpServletRequest request, HttpServletResponse response) {
            // Nothing is stored.
        }
    }
}
