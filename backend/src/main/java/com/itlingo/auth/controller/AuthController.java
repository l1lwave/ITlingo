package com.itlingo.auth.controller;

import com.itlingo.auth.dto.AuthResponse;
import com.itlingo.auth.dto.GoogleCodeExchangeRequest;
import com.itlingo.auth.dto.LoginRequest;
import com.itlingo.auth.dto.RegisterRequest;
import com.itlingo.auth.dto.UserResponse;
import com.itlingo.auth.exception.GoogleSignInUnavailableException;
import com.itlingo.auth.security.SessionCookie;
import com.itlingo.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionCookie sessionCookie;

    public AuthController(AuthService authService, SessionCookie sessionCookie) {
        this.authService = authService;
        this.sessionCookie = sessionCookie;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader(name = SessionCookie.CLIENT_HEADER, required = false) String client) {
        return signedIn(HttpStatus.CREATED, authService.register(request), client);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(name = SessionCookie.CLIENT_HEADER, required = false) String client) {
        return signedIn(HttpStatus.OK, authService.login(request), client);
    }

    // Removes the web app's session cookie (ADR 0014). Public and idempotent, so it also works when the session has
    // expired. The header check stops other sites from signing the user out.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(name = SessionCookie.CLIENT_HEADER, required = false) String client) {
        if (!SessionCookie.isWebClient(client)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, sessionCookie.clear()).build();
    }

    // Start of Google sign-in (ADR 0010). When Google is configured, Spring Security's OAuth2 redirect filter
    // answers this path before it reaches MVC (see GoogleLoginSecurity), so this method only runs when
    // GOOGLE_CLIENT_ID or GOOGLE_CLIENT_SECRET is missing: 503.
    @GetMapping("/oauth2/google")
    public ResponseEntity<Void> googleStartUnavailable() {
        throw new GoogleSignInUnavailableException();
    }

    // Second half of the Google callback: trades the one-time code from /login?code=... for the session.
    @PostMapping("/google/exchange")
    public ResponseEntity<AuthResponse> exchangeGoogleCode(
            @Valid @RequestBody GoogleCodeExchangeRequest request,
            @RequestHeader(name = SessionCookie.CLIENT_HEADER, required = false) String client) {
        return signedIn(HttpStatus.OK, authService.exchangeGoogleCode(request.code()), client);
    }

    // Deliberately NOT reading the X-User-Id header here — this service independently
    // verifies the JWT itself (see JwtAuthFilter/SecurityConfig), so the authenticated
    // principal's name (== userId, set in UserDetailsServiceImpl) is the trustworthy
    // source of identity, not a header a client could otherwise attempt to spoof.
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getProfile(authentication.getName()));
    }

    // The web app gets the JWT only in the HttpOnly cookie; every other client gets it in the body, as before.
    private ResponseEntity<AuthResponse> signedIn(HttpStatus status, AuthResponse session, String client) {
        if (!SessionCookie.isWebClient(client)) {
            return ResponseEntity.status(status).body(session);
        }
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, sessionCookie.issue(session.token()))
                .body(session.withoutToken());
    }
}
