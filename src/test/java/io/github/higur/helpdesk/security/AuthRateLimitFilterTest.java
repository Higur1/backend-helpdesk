package io.github.higur.helpdesk.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class AuthRateLimitFilterTest {

    private static class MutableClock extends Clock {
        private Instant instant = Instant.parse("2026-12-29T18:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

    @Test
    void eleventhLoginAttemptInTheSameMinuteGets429() throws Exception {
        AuthRateLimitFilter filter = new AuthRateLimitFilter(new MutableClock());

        for (int i = 0; i < 10; i++) {
            MockFilterChain chain = new MockFilterChain();
            filter.doFilter(loginRequest(), new MockHttpServletResponse(), chain);
            assertNotNull(chain.getRequest());
        }
        MockFilterChain blockedChain = new MockFilterChain();
        MockHttpServletResponse blockedResponse = new MockHttpServletResponse();
        filter.doFilter(loginRequest(), blockedResponse, blockedChain);

        assertEquals(429, blockedResponse.getStatus());
        assertNull(blockedChain.getRequest());
    }

    @Test
    void windowResetsAfterAMinute() throws Exception {
        MutableClock clock = new MutableClock();
        AuthRateLimitFilter filter = new AuthRateLimitFilter(clock);
        for (int i = 0; i < 11; i++) {
            filter.doFilter(loginRequest(), new MockHttpServletResponse(), new MockFilterChain());
        }

        clock.instant = clock.instant.plusSeconds(61);
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(loginRequest(), response, chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
    }

    @Test
    void otherEndpointsAreNotLimited() throws Exception {
        AuthRateLimitFilter filter = new AuthRateLimitFilter(new MutableClock());

        for (int i = 0; i < 15; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/customers");
            request.setServletPath("/customers");
            MockFilterChain chain = new MockFilterChain();
            filter.doFilter(request, new MockHttpServletResponse(), chain);
            assertNotNull(chain.getRequest());
        }
    }

    private MockHttpServletRequest loginRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
        request.setServletPath("/login");
        request.setRemoteAddr("192.168.0.10");
        return request;
    }
}
