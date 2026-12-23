package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomerValidationTest {

    @InjectMocks
    private CustomerValidation customerValidation;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void cpfExistsWhenCpfIsNotFoundReturnsFalse() {
        Customer customer = createCustomer(1);
        when(personRepository.findByCpf(customer.getCpf())).thenReturn(Optional.empty());

        boolean result = customerValidation.cpfExists(customer);

        assertFalse(result);
        verify(personRepository).findByCpf(customer.getCpf());
    }

    @Test
    void cpfExistsWhenCpfBelongsToAnotherPersonReturnsTrue() {
        Customer customer = createCustomer(1);
        Person found = createCustomer(2);
        when(personRepository.findByCpf(customer.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(customer);

        assertTrue(result);
    }

    @Test
    void cpfExistsWhenCpfBelongsToSameCustomerReturnsFalse() {
        Customer customer = createCustomer(1);
        Person found = createCustomer(1);
        when(personRepository.findByCpf(customer.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(customer);

        assertFalse(result);
    }

    @Test
    void cpfExistsWhenNewCustomerCpfIsFoundReturnsTrue() {
        Customer customer = createCustomer(null);
        Person found = createCustomer(2);
        when(personRepository.findByCpf(customer.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(customer);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailIsNotFoundReturnsFalse() {
        Customer customer = createCustomer(1);
        when(personRepository.findByEmail(customer.getEmail())).thenReturn(Optional.empty());

        boolean result = customerValidation.emailExists(customer);

        assertFalse(result);
        verify(personRepository).findByEmail(customer.getEmail());
    }

    @Test
    void emailExistsWhenEmailBelongsToAnotherPersonReturnsTrue() {
        Customer customer = createCustomer(1);
        Person found = createCustomer(2);
        when(personRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(customer);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailBelongsToSameCustomerReturnsFalse() {
        Customer customer = createCustomer(1);
        Person found = createCustomer(1);
        when(personRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(customer);

        assertFalse(result);
    }

    @Test
    void emailExistsWhenNewCustomerEmailIsFoundReturnsTrue() {
        Customer customer = createCustomer(null);
        Person found = createCustomer(2);
        when(personRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(customer);

        assertTrue(result);
    }

    @Test
    void haveATicketOpenOrProceedingWithOpenTicketReturnsTrue() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.OPEN)), true);
    }

    @Test
    void haveATicketOpenOrProceedingWithProceedingTicketReturnsTrue() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.PROCEEDING)), true);
    }

    @Test
    void haveATicketOpenOrProceedingWithClosedAndOpenTicketsReturnsTrue() {
        assertHaveATicketOpenOrProceeding(
                List.of(createTicket(Status.CLOSED), createTicket(Status.OPEN)),
                true
        );
    }

    @Test
    void haveATicketOpenOrProceedingWithOnlyClosedTicketsReturnsFalse() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.CLOSED)), false);
    }

    @Test
    void haveATicketOpenOrProceedingWithoutTicketsReturnsFalse() {
        assertHaveATicketOpenOrProceeding(Collections.emptyList(), false);
    }

    @Test
    void haveATicketOpenOrProceedingWhenCustomerIsNotFoundReturnsFalse() {
        Customer customer = createCustomer(99);
        when(customerRepository.findById(99)).thenReturn(Optional.empty());

        boolean result = customerValidation.haveATicketOpenOrProceeding(customer);

        assertFalse(result);
        verify(customerRepository).findById(99);
    }

    private void assertHaveATicketOpenOrProceeding(List<Ticket> tickets, boolean expected) {
        Customer customer = createCustomer(1);
        Customer found = createCustomer(1);
        found.setTickets(tickets);
        when(customerRepository.findById(1)).thenReturn(Optional.of(found));

        boolean result = customerValidation.haveATicketOpenOrProceeding(customer);

        if (expected) {
            assertTrue(result);
        } else {
            assertFalse(result);
        }
        verify(customerRepository).findById(1);
    }

    private Customer createCustomer(Integer id) {
        return new Customer(id, "Customer", "11122233344", "customer@email.com", "encoded-password");
    }

    private Ticket createTicket(Status status) {
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setCreatedAt(LocalDate.of(2026, 12, 22));
        ticket.setStatus(status.getCode());
        ticket.setTitle("Ticket title");
        ticket.setObservation("Ticket observation");
        ticket.setPriority(Priority.MEDIUM.getCode());
        return ticket;
    }
}
