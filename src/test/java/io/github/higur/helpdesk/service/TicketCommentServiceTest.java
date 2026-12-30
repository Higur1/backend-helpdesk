package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.TicketComment;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCommentRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCommentResponseDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.TicketCommentRepository;
import io.github.higur.helpdesk.repository.TicketRepository;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TicketCommentServiceTest {

    @InjectMocks
    private TicketCommentService ticketCommentService;

    @Mock
    private TicketCommentRepository commentRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private AuthenticatedPersonService authenticatedPersonService;

    @Test
    void saveAsCustomerOnOwnTicketUsesLoggedInAuthor() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(customer, Status.OPEN);
        TicketCommentRequestDTO dto = new TicketCommentRequestDTO();
        dto.setText("Any news?");

        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(commentRepository.save(any(TicketComment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketCommentResponseDTO result = ticketCommentService.save(1, dto);

        ArgumentCaptor<TicketComment> captor = ArgumentCaptor.forClass(TicketComment.class);
        verify(commentRepository).save(captor.capture());
        assertEquals("Any news?", captor.getValue().getText());
        assertEquals(customer, captor.getValue().getAuthor());
        assertEquals("Customer", result.getAuthorName());
    }

    @Test
    void saveAsCustomerOnAnotherCustomerTicketThrowsNotFound() {
        Customer owner = createCustomer(1);
        Customer other = createCustomer(2);
        Ticket ticket = createTicket(owner, Status.OPEN);
        TicketCommentRequestDTO dto = new TicketCommentRequestDTO();
        dto.setText("Snooping");

        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(other);

        assertThrows(ObjectNotFoundException.class, () -> ticketCommentService.save(1, dto));
        verify(commentRepository, never()).save(any());
    }

    @Test
    void saveOnClosedTicketThrows() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(customer, Status.CLOSED);
        TicketCommentRequestDTO dto = new TicketCommentRequestDTO();
        dto.setText("Too late");

        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(customer);

        assertThrows(DataIntegrityViolationException.class, () -> ticketCommentService.save(1, dto));
        verify(commentRepository, never()).save(any());
    }

    @Test
    void findByTicketReturnsTimelineInOrder() {
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        Ticket ticket = createTicket(customer, Status.PROCEEDING);
        TicketComment first = new TicketComment("Opened", ticket, customer);
        TicketComment second = new TicketComment("Working on it", ticket, technician);

        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(commentRepository.findByTicketIdOrderByCreatedAtAsc(1)).thenReturn(List.of(first, second));

        List<TicketCommentResponseDTO> result = ticketCommentService.findByTicket(1);

        assertEquals(2, result.size());
        assertEquals("Customer", result.get(0).getAuthorName());
        assertEquals("Technician", result.get(1).getAuthorName());
    }

    private Customer createCustomer(Integer id) {
        Customer customer = new Customer(id, "Customer", "11122233344", "customer@email.com", "password");
        customer.addProfile(Profile.CUSTOMER);
        return customer;
    }

    private Technician createTechnician(Integer id) {
        Technician technician = new Technician(id, "Technician", "99988877766", "technician@email.com", "password");
        technician.addProfile(Profile.TECHNICIAN);
        return technician;
    }

    private Ticket createTicket(Customer customer, Status status) {
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setTitle("Ticket title");
        ticket.setObservation("Observation");
        ticket.setPriority(Priority.MEDIUM.getCode());
        ticket.setStatus(status.getCode());
        ticket.setCustomer(customer);
        ticket.setTechnician(createTechnician(2));
        return ticket;
    }
}