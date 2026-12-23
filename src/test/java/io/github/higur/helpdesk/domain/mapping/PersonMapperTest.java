package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PersonMapperTest {

    private final PersonMapper mapper = new PersonMapper();

    @Test
    void toCustomUserDetailsCopiesIdentityCredentialsAndAuthorities() {
        Customer person = new Customer(
                1,
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password"
        );
        person.addProfile(Profile.ADMIN);

        CustomUserDetails result = mapper.toCustomUserDetails(person);

        assertEquals(1, result.getId());
        assertEquals("customer@email.com", result.getUsername());
        assertEquals("encoded-password", result.getPassword());
        assertEquals(
                Set.of(Profile.CUSTOMER.getDescription(), Profile.ADMIN.getDescription()),
                result.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet())
        );
        assertTrue(result.isAccountNonExpired());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.isCredentialsNonExpired());
        assertTrue(result.isEnabled());
    }

    @Test
    void toCustomUserDetailsWithoutProfilesReturnsNoAuthorities() {
        Customer person = new Customer(
                1,
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password"
        );
        person.getProfilesCode().clear();

        CustomUserDetails result = mapper.toCustomUserDetails(person);

        assertEquals(1, result.getId());
        assertEquals("customer@email.com", result.getUsername());
        assertEquals("encoded-password", result.getPassword());
        assertTrue(result.getAuthorities().isEmpty());
    }
}
