package io.github.higur.helpdesk.security.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.mapping.PersonMapper;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.security.CustomUserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PersonMapper mapper;

    @Test
    void loadUserByUsernameReturnsMappedUserDetailsWhenPersonExists() {
        Customer customer = new Customer(
                1,
                "Higor",
                "11122233344",
                "higor@email.com",
                "encoded-password"
        );
        CustomUserDetails expected = new CustomUserDetails(
                1,
                "higor@email.com",
                "encoded-password",
                Set.of(Profile.CUSTOMER),
                true
        );

        when(personRepository.findByEmail("higor@email.com")).thenReturn(Optional.of(customer));
        when(mapper.toCustomUserDetails(customer)).thenReturn(expected);

        UserDetails result = customUserDetailsService.loadUserByUsername("higor@email.com");

        assertSame(expected, result);
        verify(personRepository).findByEmail("higor@email.com");
        verify(mapper).toCustomUserDetails(customer);
    }

    @Test
    void loadUserByUsernameThrowsUsernameNotFoundExceptionWhenPersonDoesNotExist() {
        when(personRepository.findByEmail("missing@email.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("missing@email.com")
        );

        assertEquals("User Not Found!", exception.getMessage());
        verify(personRepository).findByEmail("missing@email.com");
        verifyNoInteractions(mapper);
    }
}
