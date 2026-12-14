package com.itlingo.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

/**
 * Failed or cancelled Google sign-in (ADR 0010 decision 6): back to the login screen with a fixed marker and
 * no details. Only the OAuth2 error code (for example {@code access_denied}) is logged, never tokens, codes or
 * the exception message.
 */
public class GoogleLoginFailureHandler implements AuthenticationFailureHandler {

    /** Query of the failure redirect; the target is {@code <app.frontend-url>/login?error=google} (G2). */
    public static final String FAILURE_QUERY = "error=google";

    private static final Logger log = LoggerFactory.getLogger(GoogleLoginFailureHandler.class);

    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
    private final FrontendOrigin frontend;

    public GoogleLoginFailureHandler(FrontendOrigin frontend) {
        this.frontend = frontend;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String reason = exception instanceof OAuth2AuthenticationException oauth
                ? oauth.getError().getErrorCode()
                : exception.getClass().getSimpleName();
        log.info("Google sign-in failed: {}", reason);
        endSession(request);
        redirectStrategy.sendRedirect(request, response, frontend.loginUrl(FAILURE_QUERY));
    }

    /** The HTTP session only carries the OAuth2 authorization request; it is not needed after the callback. */
    static void endSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
