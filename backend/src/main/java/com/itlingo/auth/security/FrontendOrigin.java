package com.itlingo.auth.security;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Public origin of the SPA ({@code app.frontend-url}), used to build absolute redirects after Google sign-in.
 * A relative redirect would resolve against the backend host the callback request carries, which is not where
 * the SPA's {@code /login} route lives (G2). The value is validated at startup: only an {@code http} or
 * {@code https} origin without path, query, fragment or user info is accepted, so a misconfiguration fails
 * fast instead of sending users somewhere unexpected.
 */
@Component
public class FrontendOrigin {

    static final String LOGIN_PATH = "/login";

    private final String origin;

    public FrontendOrigin(@Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.origin = validate(frontendUrl);
    }

    public String origin() {
        return origin;
    }

    /** Absolute URL of the SPA login route with the given query string (without the leading {@code ?}). */
    public String loginUrl(String query) {
        return origin + LOGIN_PATH + "?" + query;
    }

    static String validate(String value) {
        if (value == null || value.isBlank()) {
            throw invalid("it is empty");
        }
        URI uri;
        try {
            uri = new URI(value.trim());
        } catch (URISyntaxException e) {
            throw invalid("it is not a valid URI");
        }
        String scheme = uri.getScheme() == null ? null : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            throw invalid("the scheme must be http or https");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw invalid("the host is missing");
        }
        if (uri.getRawUserInfo() != null) {
            throw invalid("user info is not allowed");
        }
        String path = uri.getRawPath();
        // A single trailing slash is tolerated and dropped; any real path is rejected.
        if (path != null && !path.isEmpty() && !"/".equals(path)) {
            throw invalid("it must not contain a path");
        }
        if (uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw invalid("it must not contain a query or fragment");
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return scheme + "://" + host + (uri.getPort() == -1 ? "" : ":" + uri.getPort());
    }

    // The value is a public origin, not a secret, but it is still left out of the message on purpose:
    // the reason is enough to fix the configuration.
    private static IllegalStateException invalid(String reason) {
        return new IllegalStateException(
                "Invalid app.frontend-url (APP_FRONTEND_URL): " + reason
                        + "; expected an http(s) origin such as http://localhost:5173");
    }
}
