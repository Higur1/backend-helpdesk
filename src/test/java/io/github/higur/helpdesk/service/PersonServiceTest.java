package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    @InjectMocks
    private PersonService personService;

    @Mock
    private PersonRepository personRepository;

    @Test
    void findByEmailWithExistingEmailReturnsPerson() {
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded-password");
        when(personRepository.findByEmail("customer@email.com")).thenReturn(Optional.of(customer));

        Person result = personService.findByEmail("customer@email.com");

        assertSame(customer, result);
        assertEquals("Customer", result.getName());
        verify(personRepository).findByEmail("customer@email.com");
    }

    @Test
    void findByEmailWithNonExistingEmailThrowsNoSuchElementException() {
        when(personRepository.findByEmail("missing@email.com")).thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> personService.findByEmail("missing@email.com")
        );

        verify(personRepository).findByEmail("missing@email.com");
    }
}
