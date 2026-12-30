package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketResponseDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TicketMapperTest {

    private final TicketMapper mapper = new TicketMapper();

    @Test
    void toDtoCopiesAllResponseFields() {
        Customer customer = createCustomer(1, "Customer");
        Technician technician = createTechnician(2, "Technician");
        Ticket ticket = new Ticket(
                3,
                LocalDate.of(2026, 12, 22),
                LocalDate.of(2026, 12, 23),
                Status.CLOSED,
                "Ticket title",
                "Ticket observation",
                technician,
                customer,
                Priority.HIGH
        );

        TicketResponseDTO result = mapper.toDto(ticket);

        assertEquals(3, result.getId());
        assertEquals(LocalDate.of(2026, 12, 22), result.getCreatedAt());
        assertEquals(LocalDate.of(2026, 12, 23), result.getClosedAt());
        assertEquals(Status.CLOSED, result.getStatus());
        assertEquals("Ticket title", result.getTitle());
        assertEquals("Ticket observation", result.getObservation());
        assertEquals(2, result.getTechnicianId());
        assertEquals("Technician", result.getTechnicianName());
        assertEquals(1, result.getCustomerId());
        assertEquals("Customer", result.getCustomerName());
        assertEquals(Priority.HIGH, result.getPriority());
    }

    @Test
    void toEntityCopiesRequestFieldsCustomerAndTechnician() {
        Customer customer = createCustomer(1, "Customer");
        Technician technician = createTechnician(2, "Technician");
        TicketRequestDTO request = createRequest();

        Ticket result = mapper.toEntity(request, customer, technician);

        assertNull(result.getId());
        assertEquals(LocalDate.now(), result.getCreatedAt());
        assertNull(result.getClosedAt());
        assertEquals(Status.PROCEEDING.getCode(), result.getStatus());
        assertEquals("Updated title", result.getTitle());
        assertEquals("Updated observation", result.getObservation());
        assertSame(customer, result.getCustomer());
        assertSame(technician, result.getTechnician());
        assertEquals(Priority.LOW.getCode(), result.getPriority());
        assertEquals(LocalDate.now().plusDays(7), result.getDueAt());
    }

    @Test
    void updateEntityChangesMappedFieldsAndPreservesIdentityAndDates() {
        Customer oldCustomer = createCustomer(1, "Old Customer");
        Technician oldTechnician = createTechnician(2, "Old Technician");
        Customer newCustomer = createCustomer(3, "New Customer");
        Technician newTechnician = createTechnician(4, "New Technician");
        Ticket ticket = new Ticket(
                5,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 21),
                Status.OPEN,
                "Old title",
                "Old observation",
                oldTechnician,
                oldCustomer,
                Priority.HIGH
        );
        TicketRequestDTO request = createRequest();

        Ticket result = mapper.updateEntity(ticket, request, newCustomer, newTechnician);

        assertSame(ticket, result);
        assertEquals(5, result.getId());
        assertEquals(LocalDate.of(2026, 12, 20), result.getCreatedAt());
        assertEquals(LocalDate.of(2026, 12, 21), result.getClosedAt());
        assertEquals(Status.PROCEEDING.getCode(), result.getStatus());
        assertEquals("Updated title", result.getTitle());
        assertEquals("Updated observation", result.getObservation());
        assertEquals(Priority.LOW.getCode(), result.getPriority());
        assertSame(newCustomer, result.getCustomer());
        assertSame(newTechnician, result.getTechnician());
    }

    @Test
    void toEntityWithClosedStatusSetsClosedAtToToday(){
        Customer customer = createCustomer(1, "Customer");
        Technician technician = createTechnician(2, "Technician");
        TicketRequestDTO requestDTO = createRequest();
        requestDTO.setStatus(Status.CLOSED);

        Ticket result = mapper.toEntity(requestDTO, customer, technician);

        assertEquals(LocalDate.now(), result.getClosedAt());
        assertEquals(Status.CLOSED.getCode(), result.getStatus());
    }

    private TicketRequestDTO createRequest() {
        TicketRequestDTO request = new TicketRequestDTO();
        request.setCreatedAt(LocalDate.of(2026, 12, 19));
        request.setClosedAt(LocalDate.of(2026, 12, 24));
        request.setStatus(Status.PROCEEDING);
        request.setTitle("Updated title");
        request.setObservation("Updated observation");
        request.setTechnicianId(4);
        request.setCustomerId(3);
        request.setPriority(Priority.LOW);
        return request;
    }

    private Customer createCustomer(Integer id, String name) {
        return new Customer(id, name, "11122233344", "customer@email.com", "encoded-password");
    }

    private Technician createTechnician(Integer id, String name) {
        return new Technician(id, name, "99988877766", "technician@email.com", "encoded-password");
    }
}
