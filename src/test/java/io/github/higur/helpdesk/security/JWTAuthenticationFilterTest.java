package io.github.higur.helpdesk.security;

import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import javax.servlet.FilterChain;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JWTAuthenticationFilterTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTUtils jwtUtils;

    private JWTAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JWTAuthenticationFilter(authenticationManager, jwtUtils);
    }

    @Test
    void attemptAuthenticationReadsCredentialsAndDelegatesToAuthenticationManager() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("{\"email\":\"higor@email.com\",\"password\":\"raw-password\"}"
                .getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();
        Authentication expected = new UsernamePasswordAuthenticationToken(
                "higor@email.com",
                "raw-password",
                Collections.emptyList()
        );
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(expected);

        Authentication result = filter.attemptAuthentication(request, response);

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertSame(expected, result);
        assertEquals("higor@email.com", captor.getValue().getPrincipal());
        assertEquals("raw-password", captor.getValue().getCredentials());
        assertTrue(captor.getValue().getAuthorities().isEmpty());
    }

    @Test
    void attemptAuthenticationPropagatesInvalidCredentials() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("{\"email\":\"higor@email.com\",\"password\":\"wrong-password\"}"
                .getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();
        BadCredentialsException failure = new BadCredentialsException("Bad credentials");
        when(authenticationManager.authenticate(any(Authentication.class))).thenThrow(failure);

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> filter.attemptAuthentication(request, response)
        );

        assertSame(failure, exception);
    }

    @Test
    void attemptAuthenticationWrapsMalformedJsonInRuntimeException() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("not-json".getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> filter.attemptAuthentication(request, response)
        );

        assertTrue(exception.getCause() instanceof Exception);
    }

    @Test
    void successfulAuthenticationWritesBearerTokenAndCorsHeaders() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        CustomUserDetails principal = new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                Collections.singleton(Profile.TECHNICIAN),
                true
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
        );
        when(jwtUtils.generateToken("higor@email.com")).thenReturn("generated-token");

        filter.successfulAuthentication(request, response, chain, authentication);

        assertEquals("Bearer generated-token", response.getHeader("Authorization"));
        assertEquals("*", response.getHeader("Access-Control-Allow-Origin"));
        assertEquals("POST, PUT, GET, OPTIONS, DELETE",
                response.getHeader("Access-Control-Allow-Methods"));
        assertEquals("Authorization, Content-Type, enctype, Location",
                response.getHeader("Access-Control-Allow-Headers"));
        assertEquals("Authorization", response.getHeader("Access-Control-Expose-Headers"));
        verify(jwtUtils).generateToken("higor@email.com");
    }

    @Test
    void unsuccessfulAuthenticationWritesUnauthorizedJsonResponse() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.unsuccessfulAuthentication(
                request,
                response,
                new BadCredentialsException("Bad credentials")
        );

        String body = response.getContentAsString();
        assertEquals(401, response.getStatus());
        assertEquals("application/json", response.getContentType());
        assertTrue(body.matches("\\{\"timestamp\": \\d+, .*"));
        assertTrue(body.contains("\"status\": 401"));
        assertTrue(body.contains("\"error\": \"Unauthorized\""));
        assertTrue(body.contains("\"message\": \"Email or password invalid\""));
        assertTrue(body.contains("\"path\": \"/login\"}"));
    }
}
