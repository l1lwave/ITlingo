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

    public static final String FAILURE_REDIRECT = "/login?error=google";

    private static final Logger log = LoggerFactory.getLogger(GoogleLoginFailureHandler.class);

    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String reason = exception instanceof OAuth2AuthenticationException oauth
                ? oauth.getError().getErrorCode()
                : exception.getClass().getSimpleName();
        log.info("Google sign-in failed: {}", reason);
        endSession(request);
        redirectStrategy.sendRedirect(request, response, FAILURE_REDIRECT);
    }

    /** The HTTP session only carries the OAuth2 authorization request; it is not needed after the callback. */
    static void endSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
