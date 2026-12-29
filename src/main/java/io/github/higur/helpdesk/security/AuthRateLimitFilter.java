package io.github.higur.helpdesk.security;

import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> LIMITED_PATHS = Set.of(
            "/login",
            "/auth/forgot-password",
            "/auth/reset-password",
            "/auth/accept-invite",
            "/auth/confirm-email-change"
    );
    private static final int MAX_REQUESTS = 10;
    private static final long WINDOW_SECONDS = 60;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;

    public AuthRateLimitFilter() {
        this(Clock.systemUTC());
    }

    AuthRateLimitFilter(Clock clock) {
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!"POST".equals(request.getMethod()) || !LIMITED_PATHS.contains(request.getServletPath())) {
            filterChain.doFilter(request, response);
            return;
        }
        String key = request.getRemoteAddr() + " " + request.getServletPath();
        Instant now = clock.instant();
        Window window = windows.compute(key, (k, current) -> {
            if (current == null || current.start.plusSeconds(WINDOW_SECONDS).isBefore(now)) {
                return new Window(now, 1);
            }
            return new Window(current.start, current.count + 1);
        });
        if (window.count > MAX_REQUESTS) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":429,\"error\":\"Too many requests\",\"message\":\"Try again in a minute\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private static class Window {
        private final Instant start;
        private final int count;

        private Window(Instant start, int count) {
            this.start = start;
            this.count = count;
        }
    }
}
