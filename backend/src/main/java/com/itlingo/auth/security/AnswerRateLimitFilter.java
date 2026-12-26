package com.itlingo.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Limits POST /api/answers per user. Must run after {@link JwtAuthFilter}; a request without a user is passed
 * on uncounted, because the authorization rules reject it.
 */
@Component
public class AnswerRateLimitFilter extends OncePerRequestFilter {

    static final String ANSWERS = "/api/answers";

    private final FixedWindowRateLimiter limiter;

    public AnswerRateLimitFilter(@Value("${security.rate-limit.answers-per-user-per-minute:120}") int answers) {
        this.limiter = new FixedWindowRateLimiter(answers, Duration.ofMinutes(1));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !ANSWERS.equals(RateLimitResponse.path(request));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication user = SecurityContextHolder.getContext().getAuthentication();
        long retryAfter = user == null ? 0 : limiter.tryAcquire(user.getName());
        if (retryAfter > 0) {
            RateLimitResponse.write(response, retryAfter);
            return;
        }
        chain.doFilter(request, response);
    }
}
