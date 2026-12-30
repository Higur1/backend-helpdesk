package io.github.higur.helpdesk.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCustomerUpdateDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketResponseDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.domain.mapping.TicketMapper;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import io.github.higur.helpdesk.repository.TicketRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @InjectMocks
    private TicketService ticketService;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private TicketMapper mapper;

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AuthenticatedPersonService authenticatedPersonService;

    @BeforeEach
    void setUp() {
        Technician admin = new Technician(99, "Admin", "11122233344", "admin@email.com", "encoded-password");
        admin.addProfile(Profile.ADMIN);
        lenient().when(authenticatedPersonService.current()).thenReturn(admin);
    }

    @Test
    void findByIdWithExistingIdReturnsDto() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketResponseDTO expected = createResponse(1, Status.OPEN);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(mapper.toDto(ticket)).thenReturn(expected);

        TicketResponseDTO result = ticketService.findById(1);

        assertEquals(1, result.getId());
        assertEquals("Ticket title", result.getTitle());
        assertEquals(Status.OPEN, result.getStatus());
        verify(ticketRepository).findById(1);
        verify(mapper).toDto(ticket);
    }

    @Test
    void findByIdWithNonExistingIdThrowsObjectNotFoundException() {
        when(ticketRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.findById(99)
        );

        assertEquals("Ticket Not Found!", exception.getMessage());
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllReturnsDtoListConvertedByMapper() {
        Ticket firstTicket = createTicket(1, Status.OPEN);
        Ticket secondTicket = createTicket(2, Status.PROCEEDING);
        TicketResponseDTO firstDto = createResponse(1, Status.OPEN);
        TicketResponseDTO secondDto = createResponse(2, Status.PROCEEDING);

        when(ticketRepository.findByTitleContainingIgnoreCase(eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(firstTicket, secondTicket)));
        when(mapper.toDto(firstTicket)).thenReturn(firstDto);
        when(mapper.toDto(secondTicket)).thenReturn(secondDto);

        Page<TicketResponseDTO> result = ticketService.findAll(null, null, PageRequest.of(0, 20));

        assertEquals(2, result.getContent().size());
        assertEquals(1, result.getContent().get(0).getId());
        assertEquals(2, result.getContent().get(1).getId());
        verify(ticketRepository).findByTitleContainingIgnoreCase(eq(""), any(Pageable.class));
    }

    @Test
    void saveWithExistingCustomerAndTechnicianSavesAndReturnsDto() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketResponseDTO expected = createResponse(1, Status.OPEN);

        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.of(technician));
        when(mapper.toEntity(request, customer, technician)).thenReturn(ticket);
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expected);

        TicketResponseDTO result = ticketService.save(request);

        assertEquals(1, result.getId());
        verify(mapper).toEntity(request, customer, technician);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void saveWithNonExistingCustomerThrowsObjectNotFoundException() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        when(customerRepository.findById(1)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.save(request)
        );

        assertEquals("Customer Not Found", exception.getMessage());
        verifyNoInteractions(technicianRepository);
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void saveWithNonExistingTechnicianThrowsObjectNotFoundException() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        Customer customer = createCustomer(1);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.save(request)
        );

        assertEquals("Technician Not Found", exception.getMessage());
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

@Test
    void saveWithDeactivatedCustomerThrowsDataIntegrityViolationException() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        Customer customer = createCustomer(1);
        customer.setActive(false);
        Technician technician = createTechnician(2);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.of(technician));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> ticketService.save(request)
        );

        assertEquals("Customer is deactivated", exception.getMessage());
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void saveWithDeactivatedTechnicianThrowsDataIntegrityViolationException() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        technician.setActive(false);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.of(technician));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> ticketService.save(request)
        );

        assertEquals("Technician is deactivated", exception.getMessage());
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateWithDeactivatedTechnicianThrowsDataIntegrityViolationException() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketRequestDTO request = createRequest(Status.PROCEEDING);
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        technician.setActive(false);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.of(technician));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> ticketService.update(1, request)
        );

        assertEquals("Technician is deactivated", exception.getMessage());
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateClosingTicketSetsClosedAtAndChangesCustomerAndTechnician() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketRequestDTO request = createRequest(Status.CLOSED);
        request.setCustomerId(3);
        request.setTechnicianId(4);
        Customer newCustomer = createCustomer(3);
        Technician newTechnician = createTechnician(4);

        TicketResponseDTO result = executeSuccessfulUpdate(ticket, request, newCustomer, newTechnician);

        assertEquals(1, result.getId());
        assertEquals(LocalDate.now(), ticket.getClosedAt());
        verify(mapper).updateEntity(ticket, request, newCustomer, newTechnician);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateReopeningClosedTicketThrows() {
        Ticket ticket = createTicket(1, Status.CLOSED);
        ticket.setClosedAt(LocalDate.of(2026, 12, 20));
        TicketRequestDTO request = createRequest(Status.PROCEEDING);
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(customerRepository.findById(request.getCustomerId())).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(request.getTechnicianId())).thenReturn(Optional.of(technician));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> ticketService.update(1, request)
        );

        assertEquals("Closed ticket cannot be reopened", exception.getMessage());
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateKeepingClosedStatusKeepsClosedAt() {
        LocalDate closedAt = LocalDate.of(2026, 12, 20);
        Ticket ticket = createTicket(1, Status.CLOSED);
        ticket.setClosedAt(closedAt);
        TicketRequestDTO request = createRequest(Status.CLOSED);
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);

        executeSuccessfulUpdate(ticket, request, customer, technician);

        assertEquals(closedAt, ticket.getClosedAt());
        verify(mapper).updateEntity(ticket, request, customer, technician);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateWithNonExistingTicketThrowsObjectNotFoundException() {
        TicketRequestDTO request = createRequest(Status.OPEN);
        when(ticketRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.update(99, request)
        );

        assertEquals("Ticket Not Found", exception.getMessage());
        verifyNoInteractions(customerRepository);
        verifyNoInteractions(technicianRepository);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateWithNonExistingCustomerThrowsObjectNotFoundException() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketRequestDTO request = createRequest(Status.OPEN);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(customerRepository.findById(1)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.update(1, request)
        );

        assertEquals("Customer not found", exception.getMessage());
        verifyNoInteractions(technicianRepository);
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateWithNonExistingTechnicianThrowsObjectNotFoundException() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketRequestDTO request = createRequest(Status.OPEN);
        Customer customer = createCustomer(1);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.update(1, request)
        );

        assertEquals("Technician not found", exception.getMessage());
        verifyNoInteractions(mapper);
        verify(ticketRepository, never()).save(any());
    }

    private TicketResponseDTO executeSuccessfulUpdate(
            Ticket ticket,
            TicketRequestDTO request,
            Customer customer,
            Technician technician
    ) {
        TicketResponseDTO expected = createResponse(ticket.getId(), request.getStatus());

        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        when(customerRepository.findById(request.getCustomerId())).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(request.getTechnicianId())).thenReturn(Optional.of(technician));
        when(mapper.updateEntity(ticket, request, customer, technician)).thenReturn(ticket);
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expected);

        return ticketService.update(ticket.getId(), request);
    }

    @Test
    void findAllAsCustomerReturnsOnlyOwnTickets() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketResponseDTO expected = createResponse(1, Status.OPEN);
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(ticketRepository.findByCustomerIdAndTitleContainingIgnoreCase(eq(1), eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(ticket)));
        when(mapper.toDto(ticket)).thenReturn(expected);

        Page<TicketResponseDTO> result = ticketService.findAll(null, null, PageRequest.of(0, 20));

        assertEquals(1, result.getContent().size());
        verify(ticketRepository).findByCustomerIdAndTitleContainingIgnoreCase(eq(1), eq(""), any(Pageable.class));
        verify(ticketRepository, never()).findByTitleContainingIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void findAllWithStatusFiltersByStatusCode() {
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketResponseDTO expected = createResponse(1, Status.OPEN);
        when(ticketRepository.findByStatusAndTitleContainingIgnoreCase(eq(Status.OPEN.getCode()), eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(ticket)));
        when(mapper.toDto(ticket)).thenReturn(expected);

        Page<TicketResponseDTO> result = ticketService.findAll(null, Status.OPEN, PageRequest.of(0, 20));

        assertEquals(1, result.getContent().size());
        verify(ticketRepository).findByStatusAndTitleContainingIgnoreCase(eq(Status.OPEN.getCode()), eq(""), any(Pageable.class));
    }

    @Test
    void findAllAsCustomerWithStatusKeepsOwnTicketsOnly() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(1, Status.CLOSED);
        TicketResponseDTO expected = createResponse(1, Status.CLOSED);
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(ticketRepository.findByCustomerIdAndStatusAndTitleContainingIgnoreCase(eq(1), eq(Status.CLOSED.getCode()), eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(ticket)));
        when(mapper.toDto(ticket)).thenReturn(expected);

        Page<TicketResponseDTO> result = ticketService.findAll(null, Status.CLOSED, PageRequest.of(0, 20));

        assertEquals(1, result.getContent().size());
        verify(ticketRepository).findByCustomerIdAndStatusAndTitleContainingIgnoreCase(eq(1), eq(Status.CLOSED.getCode()), eq(""), any(Pageable.class));
        verify(ticketRepository, never()).findByStatusAndTitleContainingIgnoreCase(any(), anyString(), any(Pageable.class));
    }

    @Test
    void findByIdAsCustomerHidesTicketFromAnotherCustomer() {
        Customer customer = createCustomer(7);
        Ticket ticket = createTicket(1, Status.OPEN);
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> ticketService.findById(1)
        );

        assertEquals("Ticket Not Found!", exception.getMessage());
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAsCustomerIgnoresCustomerIdFromBody() {
        Customer customer = createCustomer(1);
        Technician technician = createTechnician(2);
        TicketRequestDTO request = createRequest(Status.OPEN);
        request.setCustomerId(999);
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketResponseDTO expected = createResponse(1, Status.OPEN);
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(technicianRepository.findById(2)).thenReturn(Optional.of(technician));
        when(mapper.toEntity(request, customer, technician)).thenReturn(ticket);
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expected);

        TicketResponseDTO result = ticketService.save(request);

        assertEquals(1, result.getCustomerId());
        verify(customerRepository).findById(1);
        verify(customerRepository, never()).findById(999);
    }

    private TicketRequestDTO createRequest(Status status) {
        TicketRequestDTO request = new TicketRequestDTO();
        request.setStatus(status);
        request.setTitle("Ticket title");
        request.setObservation("Ticket observation");
        request.setTechnicianId(2);
        request.setCustomerId(1);
        request.setPriority(Priority.MEDIUM);
        return request;
    }

    private Ticket createTicket(Integer id, Status status) {
        return new Ticket(
                id,
                LocalDate.of(2026, 12, 22),
                null,
                status,
                "Ticket title",
                "Ticket observation",
                createTechnician(2),
                createCustomer(1),
                Priority.MEDIUM
        );
    }

    private TicketResponseDTO createResponse(Integer id, Status status) {
        TicketResponseDTO response = new TicketResponseDTO();
        response.setId(id);
        response.setStatus(status);
        response.setTitle("Ticket title");
        response.setObservation("Ticket observation");
        response.setTechnicianId(2);
        response.setTechnicianName("Technician");
        response.setCustomerId(1);
        response.setCustomerName("Customer");
        response.setPriority(Priority.MEDIUM);
        return response;
    }

    private Customer createCustomer(Integer id) {
        return new Customer(id, "Customer", "11122233344", "customer@email.com", "encoded-password");
    }

    private Technician createTechnician(Integer id) {
        return new Technician(id, "Technician", "99988877766", "technician@email.com", "encoded-password");
    }

    @Test
    void updateAsCustomerChangesTitleAndObservationWhileOpen() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(1, Status.OPEN);
        TicketCustomerUpdateDTO dto = new TicketCustomerUpdateDTO();
        dto.setTitle("New title");
        dto.setObservation("More details");
        TicketResponseDTO expected = createResponse(1, Status.OPEN);
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expected);

        ticketService.updateAsCustomer(1, dto);

        assertEquals("New title", ticket.getTitle());
        assertEquals("More details", ticket.getObservation());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateAsCustomerAfterWorkStartedThrows() {
        Customer customer = createCustomer(1);
        Ticket ticket = createTicket(1, Status.PROCEEDING);
        TicketCustomerUpdateDTO dto = new TicketCustomerUpdateDTO();
        dto.setTitle("New title");
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(authenticatedPersonService.current()).thenReturn(customer);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> ticketService.updateAsCustomer(1, dto)
        );

        assertEquals("Ticket can only be edited while open", exception.getMessage());
        verify(ticketRepository, never()).save(any());
    }
}
