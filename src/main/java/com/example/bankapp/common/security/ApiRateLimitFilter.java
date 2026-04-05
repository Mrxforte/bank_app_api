package com.example.bankapp.common.security;

import com.example.bankapp.common.exception.BusinessException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ApiRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_WINDOW = 300;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final Map<String, RequestWindow> requests = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (isWhitelistedPath(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = extractClientIp(request);
        RequestWindow state = requests.compute(clientIp, (ip, previous) -> updateWindow(previous));

        if (state.requests() > MAX_REQUESTS_PER_WINDOW) {
            throw new BusinessException("error.security.rate-limit", HttpStatus.TOO_MANY_REQUESTS);
        }

        filterChain.doFilter(request, response);
    }

    private RequestWindow updateWindow(RequestWindow previous) {
        Instant now = Instant.now();
        if (previous == null || now.isAfter(previous.windowStart().plus(WINDOW))) {
            return new RequestWindow(1, now);
        }
        return new RequestWindow(previous.requests() + 1, previous.windowStart());
    }

    private boolean isWhitelistedPath(String path) {
        return path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/actuator/health");
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private record RequestWindow(int requests, Instant windowStart) {
    }
}
