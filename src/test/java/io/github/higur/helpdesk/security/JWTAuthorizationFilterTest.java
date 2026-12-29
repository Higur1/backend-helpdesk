package io.github.higur.helpdesk.security;

import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import javax.servlet.FilterChain;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JWTAuthorizationFilterTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTUtils jwtUtils;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private FilterChain chain;

    private JWTAuthorizationFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        filter = new JWTAuthorizationFilter(
                authenticationManager,
                jwtUtils,
                customUserDetailsService
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternalWithoutAuthorizationHeaderContinuesChainWithoutAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtUtils);
        verifyNoInteractions(customUserDetailsService);
    }

    @Test
    void doFilterInternalWithNonBearerHeaderContinuesChainWithoutAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic dXNlcjpwYXNzd29yZA==");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtUtils);
        verifyNoInteractions(customUserDetailsService);
    }

    @Test
    void doFilterInternalWithInvalidTokenContinuesChainWithoutAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtUtils.validToken("invalid-token")).thenReturn(false);

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtUtils).validToken("invalid-token");
        verifyNoInteractions(customUserDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternalWithValidTokenAuthenticatesUserAndContinuesChain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        CustomUserDetails userDetails = new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                Collections.singleton(Profile.TECHNICIAN),
                true
        );

        when(jwtUtils.validToken("valid-token")).thenReturn(true);
        when(jwtUtils.getUsername("valid-token")).thenReturn("higor@email.com");
        when(customUserDetailsService.loadUserByUsername("higor@email.com"))
                .thenReturn(userDetails);

        filter.doFilterInternal(request, response, chain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals("higor@email.com", authentication.getPrincipal());
        assertNull(authentication.getCredentials());

        Set<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertEquals(Collections.singleton("ROLE_TECHNICIAN"), authorities);

        verify(jwtUtils).validToken("valid-token");
        verify(jwtUtils).getUsername("valid-token");
        verify(customUserDetailsService).loadUserByUsername("higor@email.com");
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternalWithTokenOfMissingUserContinuesChainWithoutAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtUtils.validToken("valid-token")).thenReturn(true);
        when(jwtUtils.getUsername("valid-token")).thenReturn("gone@email.com");
        when(customUserDetailsService.loadUserByUsername("gone@email.com"))
                .thenThrow(new UsernameNotFoundException("User Not Found!"));

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternalWithTokenOfDeactivatedUserContinuesChainWithoutAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        CustomUserDetails userDetails = new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                Collections.singleton(Profile.TECHNICIAN),
                false
        );

        when(jwtUtils.validToken("valid-token")).thenReturn(true);
        when(jwtUtils.getUsername("valid-token")).thenReturn("higor@email.com");
        when(customUserDetailsService.loadUserByUsername("higor@email.com"))
                .thenReturn(userDetails);

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(request, response);
    }
}
