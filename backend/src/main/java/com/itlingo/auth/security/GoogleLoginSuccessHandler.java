package com.itlingo.auth.security;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.GoogleIdentity;
import com.itlingo.auth.exception.AccountConflictException;
import com.itlingo.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Runs after Spring Security has completed the Google authorisation code flow and validated the ID token
 * (signature, issuer, audience, expiry, nonce). Applies the account rules, issues the app JWT and hands it to
 * the frontend through a one-time code (ADR 0010): {@code <app.frontend-url>/login?code=...}. The JWT itself
 * never appears in a URL. Anything that is not a verified Google identity ends at
 * {@code <app.frontend-url>/login?error=google}. Redirects are absolute (G2): a relative one would resolve
 * against the backend host of the callback request instead of the SPA.
 */
@Component
public class GoogleLoginSuccessHandler implements AuthenticationSuccessHandler {

    /** Query prefix of the success redirect; the one-time code follows it. */
    public static final String SUCCESS_QUERY_PREFIX = "code=";

    private static final Logger log = LoggerFactory.getLogger(GoogleLoginSuccessHandler.class);

    private final AuthService authService;
    private final GoogleLoginCodeStore codeStore;
    private final FrontendOrigin frontend;
    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    public GoogleLoginSuccessHandler(AuthService authService, GoogleLoginCodeStore codeStore,
                                     FrontendOrigin frontend) {
        this.authService = authService;
        this.codeStore = codeStore;
        this.frontend = frontend;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        GoogleLoginFailureHandler.endSession(request);
        // Neither Google's callback query nor our one-time code should travel on as a Referer.
        response.setHeader("Referrer-Policy", "no-referrer");
        String failure = frontend.loginUrl(GoogleLoginFailureHandler.FAILURE_QUERY);
        Optional<GoogleIdentity> identity = verifiedIdentity(authentication);
        if (identity.isEmpty()) {
            log.info("Google sign-in refused: no verified email");
            redirectStrategy.sendRedirect(request, response, failure);
            return;
        }
        String target;
        try {
            AuthResponse session = authService.googleSignIn(identity.get());
            target = frontend.loginUrl(SUCCESS_QUERY_PREFIX + codeStore.issue(session));
        } catch (AccountConflictException e) {
            log.info("Google sign-in refused: the email belongs to a password account");
            target = failure;
        } catch (RuntimeException e) {
            // Class name only: messages may contain user data.
            log.warn("Google sign-in failed after the callback: {}", e.getClass().getSimpleName());
            target = failure;
        }
        redirectStrategy.sendRedirect(request, response, target);
    }

    /** The OIDC user's email, only when Google says it is verified ({@code email_verified == true}). */
    static Optional<GoogleIdentity> verifiedIdentity(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser user)) {
            return Optional.empty();
        }
        String email = user.getEmail();
        if (!Boolean.TRUE.equals(user.getEmailVerified()) || email == null || email.isBlank()) {
            return Optional.empty();
        }
        String name = user.getFullName();
        return Optional.of(new GoogleIdentity(email.trim(), name == null ? null : name.trim()));
    }
}
