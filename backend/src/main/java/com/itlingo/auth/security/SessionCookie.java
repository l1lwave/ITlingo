package com.itlingo.auth.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * The web app's session cookie (ADR 0014): it holds the JWT, and page scripts cannot read it. Clients that do not
 * send {@code X-ITlingo-Client: web} (iOS) never get it and keep using the Authorization header.
 */
@Component
public class SessionCookie {

    public static final String NAME = "itlingo_session";

    /**
     * Sent by the web app with every API request. Another site cannot send it without a CORS preflight, so it is
     * also the CSRF protection of requests that are authenticated by the cookie.
     */
    public static final String CLIENT_HEADER = "X-ITlingo-Client";
    static final String WEB_CLIENT = "web";

    /** Only the API needs the cookie; pages and static files are served without it. */
    private static final String PATH = "/api";

    private final boolean secure;
    private final Duration lifetime;

    public SessionCookie(@Value("${security.session-cookie.secure:true}") boolean secure,
                         @Value("${jwt.expiration-ms}") long jwtExpirationMs) {
        this.secure = secure;
        this.lifetime = Duration.ofMillis(jwtExpirationMs);
    }

    /** Whether the value of {@link #CLIENT_HEADER} (null when absent) is the web app's. */
    public static boolean isWebClient(String clientHeader) {
        return WEB_CLIENT.equals(clientHeader);
    }

    /** The JWT from the request's session cookie, or null when there is none. */
    static String read(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (NAME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /** Set-Cookie value that starts a session; the cookie lives as long as the JWT in it. */
    public String issue(String jwt) {
        return build(jwt, lifetime);
    }

    /** Set-Cookie value that removes the cookie. A browser removes it only if name, path and flags are the same. */
    public String clear() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(PATH)
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
