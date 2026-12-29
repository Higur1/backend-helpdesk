package io.github.higur.helpdesk.security;

import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomUserDetailsTest {

    @Test
    void exposesIdUsernamePasswordAndAuthoritiesFromProfiles() {
        CustomUserDetails userDetails = userDetails(Set.of(Profile.ADMIN, Profile.TECHNICIAN), true);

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
        CustomUserDetails userDetails = userDetails(Set.of(Profile.CUSTOMER), true);

        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
    }

    @Test
    void emptyProfilesProduceEmptyAuthorities() {
        CustomUserDetails userDetails = userDetails(Collections.emptySet(), true);

        assertTrue(userDetails.getAuthorities().isEmpty());
    }

    @Test
    void enabledWhenPersonIsActive() {
        assertTrue(userDetails(Set.of(Profile.CUSTOMER), true).isEnabled());
    }

    @Test
    void disabledWhenPersonIsDeactivated() {
        assertFalse(userDetails(Set.of(Profile.CUSTOMER), false).isEnabled());
    }

    private CustomUserDetails userDetails(Set<Profile> profiles, boolean active) {
        return new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                profiles,
                active
        );
    }
}