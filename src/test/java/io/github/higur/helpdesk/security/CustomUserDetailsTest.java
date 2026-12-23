package io.github.higur.helpdesk.security;

import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomUserDetailsTest {

    @Test
    void exposesIdUsernamePasswordAndAuthoritiesFromProfiles() {
        CustomUserDetails userDetails = new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                Set.of(Profile.ADMIN, Profile.TECHNICIAN)
        );

        Set<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertEquals(1, userDetails.getId());
        assertEquals("higor@email.com", userDetails.getUsername());
        assertEquals("encoded-password", userDetails.getPassword());
        assertEquals(Set.of("ROLE_ADMIN", "ROLE_TECHNICIAN"), authorities);
    }

    @Test
    void accountFlagsAreAlwaysTrue() {
        CustomUserDetails userDetails = new CustomUserDetails(
                2,
                "customer@email.com",
                "encoded-password",
                Set.of(Profile.CUSTOMER)
        );

        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void emptyProfilesProduceEmptyAuthorities() {
        CustomUserDetails userDetails = new CustomUserDetails(
                3,
                "without-profile@email.com",
                "encoded-password",
                Collections.emptySet()
        );

        assertTrue(userDetails.getAuthorities().isEmpty());
    }
}
