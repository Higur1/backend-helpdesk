package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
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
        CustomerRequestDTO data = createRequestDTO();
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.empty());

        boolean result = customerValidation.cpfExists(data, 1);

        assertFalse(result);
        verify(personRepository).findByCpf(data.getCpf());
    }

    @Test
    void cpfExistsWhenCpfBelongsToAnotherPersonReturnsTrue() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(2);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(data, 1);

        assertTrue(result);
    }

    @Test
    void cpfExistsWhenCpfBelongsToSameCustomerReturnsFalse() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(1);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(data, 1);

        assertFalse(result);
    }

    @Test
    void cpfExistsWhenNewCustomerCpfIsFoundReturnsTrue() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(2);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = customerValidation.cpfExists(data, null);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailIsNotFoundReturnsFalse() {
        CustomerRequestDTO data = createRequestDTO();
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.empty());

        boolean result = customerValidation.emailExists(data, 1);

        assertFalse(result);
        verify(personRepository).findByEmail(data.getEmail());
    }

    @Test
    void emailExistsWhenEmailBelongsToAnotherPersonReturnsTrue() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(2);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(data, 1);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailBelongsToSameCustomerReturnsFalse() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(1);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(data, 1);

        assertFalse(result);
    }

    @Test
    void emailExistsWhenNewCustomerEmailIsFoundReturnsTrue() {
        CustomerRequestDTO data = createRequestDTO();
        Person found = createCustomer(2);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = customerValidation.emailExists(data, null);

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

    private CustomerRequestDTO createRequestDTO() {
        CustomerRequestDTO data = new CustomerRequestDTO();
        data.setName("Customer");
        data.setCpf("11122233344");
        data.setEmail("customer@email.com");
        return data;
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