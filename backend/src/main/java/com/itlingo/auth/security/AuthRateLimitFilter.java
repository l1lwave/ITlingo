package com.itlingo.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Limits login, registration and the Google code exchange per client IP (see {@link ClientIpResolver}) to slow
 * down password guessing and account spam. Login is also limited per account, in {@link LoginAccountLimiter}.
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    static final String LOGIN = "/api/auth/login";
    static final String REGISTER = "/api/auth/register";
    static final String GOOGLE_EXCHANGE = "/api/auth/google/exchange";

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final ClientIpResolver clientIp;
    private final Map<String, FixedWindowRateLimiter> limiters;

    public AuthRateLimitFilter(
            @Value("${security.rate-limit.trusted-proxies:0}") int trustedProxies,
            @Value("${security.rate-limit.login-per-ip-per-minute:10}") int login,
            @Value("${security.rate-limit.register-per-ip-per-minute:5}") int register,
            @Value("${security.rate-limit.google-exchange-per-ip-per-minute:10}") int googleExchange) {
        this.clientIp = new ClientIpResolver(trustedProxies);
        this.limiters = Map.of(
                LOGIN, new FixedWindowRateLimiter(login, WINDOW),
                REGISTER, new FixedWindowRateLimiter(register, WINDOW),
                GOOGLE_EXCHANGE, new FixedWindowRateLimiter(googleExchange, WINDOW));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !limiters.containsKey(RateLimitResponse.path(request));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long retryAfter = limiters.get(RateLimitResponse.path(request)).tryAcquire(clientIp.resolve(request));
        if (retryAfter > 0) {
            RateLimitResponse.write(response, retryAfter);
            return;
        }
        chain.doFilter(request, response);
    }
}
