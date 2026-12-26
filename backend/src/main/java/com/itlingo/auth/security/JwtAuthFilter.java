package com.itlingo.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Authenticates a request by the JWT in the Authorization header (iOS) or in the {@link SessionCookie} (web app).
 * The cookie is used only when there is no Authorization header at all: a bad header is never replaced by it.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    /** Methods that change nothing, so they need no CSRF protection. */
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        boolean fromCookie = authHeader == null;
        String token = fromCookie ? SessionCookie.read(request) : bearerToken(authHeader);
        if (token == null || !jwtUtil.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = jwtUtil.extractUserId(token);
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails;
            try {
                userDetails = userDetailsService.loadUserByUsername(userId);
            } catch (UsernameNotFoundException e) {
                // The token is valid but its user no longer exists: go on without a user, so protected
                // endpoints answer like for a missing token and public ones still work.
                filterChain.doFilter(request, response);
                return;
            }
            // CSRF (ADR 0014): browsers attach the cookie by themselves, but only the web app can add this header.
            if (fromCookie && !SAFE_METHODS.contains(request.getMethod())
                    && !SessionCookie.isWebClient(request.getHeader(SessionCookie.CLIENT_HEADER))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }

    private static String bearerToken(String authHeader) {
        return authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null;
    }
}
