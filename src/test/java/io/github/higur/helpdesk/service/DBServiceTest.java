package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import io.github.higur.helpdesk.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DBServiceTest {

    @InjectMocks
    private DBService dbService;

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    void dbStartSavesSeedTechniciansCustomersAndTickets() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(technicianRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(ticketRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        dbService.dbStart();

        ArgumentCaptor<List<Technician>> techniciansCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<Customer>> customersCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<Ticket>> ticketsCaptor = ArgumentCaptor.forClass(List.class);

        verify(technicianRepository).saveAll(techniciansCaptor.capture());
        verify(customerRepository).saveAll(customersCaptor.capture());
        verify(ticketRepository).saveAll(ticketsCaptor.capture());
        verify(passwordEncoder, times(24)).encode(anyString());
        verify(passwordEncoder).encode("123");
        verify(passwordEncoder).encode("abc");

        List<Technician> technicians = techniciansCaptor.getValue();
        List<Customer> customers = customersCaptor.getValue();
        List<Ticket> tickets = ticketsCaptor.getValue();

        assertEquals(12, technicians.size());
        assertEquals(12, customers.size());
        assertEquals(10, tickets.size());

        assertEquals("Higor", technicians.get(0).getName());
        assertEquals("encoded-password", technicians.get(0).getPassword());
        assertEquals(Set.of(Profile.ADMIN, Profile.TECHNICIAN), technicians.get(0).getProfiles());
        assertEquals(Set.of(Profile.TECHNICIAN), technicians.get(1).getProfiles());

        assertEquals("Linus Torvalds", customers.get(0).getName());
        assertEquals("encoded-password", customers.get(0).getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), customers.get(0).getProfiles());
        assertEquals(Set.of(Profile.ADMIN, Profile.CUSTOMER), customers.get(2).getProfiles());

        Ticket firstTicket = tickets.get(0);
        assertEquals("ticket 01", firstTicket.getTitle());
        assertEquals(Status.OPEN.getCode(), firstTicket.getStatus());
        assertEquals(Priority.MEDIUM.getCode(), firstTicket.getPriority());
        assertEquals(LocalDate.now().minusDays(1), firstTicket.getCreatedAt());
        assertNull(firstTicket.getClosedAt());
        assertSame(technicians.get(0), firstTicket.getTechnician());
        assertSame(customers.get(0), firstTicket.getCustomer());

        Ticket closedTicket = tickets.get(1);
        assertEquals(Status.CLOSED.getCode(), closedTicket.getStatus());
        assertEquals(LocalDate.now(), closedTicket.getClosedAt());
        assertTrue(tickets.stream().allMatch(ticket -> ticket.getTechnician() != null));
        assertTrue(tickets.stream().allMatch(ticket -> ticket.getCustomer() != null));
    }

    @Test
    void dbStartDoesNotPropagateTechnicianRepositoryException() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(technicianRepository.saveAll(any())).thenThrow(new RuntimeException("database unavailable"));

        assertDoesNotThrow(() -> dbService.dbStart());

        verify(passwordEncoder, times(12)).encode(anyString());
        verify(technicianRepository).saveAll(any());
        verify(customerRepository, never()).saveAll(any());
        verify(ticketRepository, never()).saveAll(any());
    }

    @Test
    void dbStartDoesNotPropagateTicketRepositoryException() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(technicianRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(ticketRepository.saveAll(any())).thenThrow(new RuntimeException("database unavailable"));

        assertDoesNotThrow(() -> dbService.dbStart());

        verify(passwordEncoder, times(24)).encode(anyString());
        verify(technicianRepository).saveAll(any());
        verify(customerRepository).saveAll(any());
        verify(ticketRepository).saveAll(any());
    }

    @Test
    void dbStartSkipsSeedWhenDatabaseAlreadyHasTechnicians() {
        when(technicianRepository.count()).thenReturn(12L);

        dbService.dbStart();

        verify(technicianRepository, never()).saveAll(any());
        verify(customerRepository, never()).saveAll(any());
        verify(ticketRepository, never()).saveAll(any());
        verify(passwordEncoder, never()).encode(anyString());
    }
}
