package io.github.higur.helpdesk.domain;

import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TicketTest {

    @Test
    void defaultConstructorLeavesFieldsNull() {
        Ticket ticket = new Ticket();

        assertNull(ticket.getId());
        assertNull(ticket.getCreatedAt());
        assertNull(ticket.getClosedAt());
        assertNull(ticket.getStatus());
        assertNull(ticket.getPriority());
        assertNull(ticket.getTitle());
        assertNull(ticket.getObservation());
        assertNull(ticket.getTechnician());
        assertNull(ticket.getCustomer());
    }

    @Test
    void constructorWithEnumsSetsFieldsAndCodes() {
        LocalDate createdAt = LocalDate.of(2026, 12, 20);
        LocalDate closedAt = LocalDate.of(2026, 12, 22);
        Technician technician = new Technician(2, "Technician", "99988877766", "technician@email.com", "password");
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "password");

        Ticket ticket = new Ticket(
                10,
                createdAt,
                closedAt,
                Status.CLOSED,
                "Ticket title",
                "Ticket observation",
                technician,
                customer,
                Priority.HIGH
        );

        assertEquals(10, ticket.getId());
        assertEquals(createdAt, ticket.getCreatedAt());
        assertEquals(closedAt, ticket.getClosedAt());
        assertEquals(Status.CLOSED.getCode(), ticket.getStatus());
        assertEquals(Priority.HIGH.getCode(), ticket.getPriority());
        assertEquals("Ticket title", ticket.getTitle());
        assertEquals("Ticket observation", ticket.getObservation());
        assertSame(technician, ticket.getTechnician());
        assertSame(customer, ticket.getCustomer());
    }

    @Test
    void constructorWithCodesSetsFieldsAndLeavesIdNull() {
        LocalDate createdAt = LocalDate.of(2026, 12, 21);
        Technician technician = new Technician();
        Customer customer = new Customer();

        Ticket ticket = new Ticket(
                createdAt,
                null,
                Status.PROCEEDING.getCode(),
                "Ticket title",
                "Ticket observation",
                technician,
                customer,
                Priority.LOW.getCode()
        );

        assertNull(ticket.getId());
        assertEquals(createdAt, ticket.getCreatedAt());
        assertNull(ticket.getClosedAt());
        assertEquals(Status.PROCEEDING.getCode(), ticket.getStatus());
        assertEquals(Priority.LOW.getCode(), ticket.getPriority());
        assertEquals("Ticket title", ticket.getTitle());
        assertEquals("Ticket observation", ticket.getObservation());
        assertSame(technician, ticket.getTechnician());
        assertSame(customer, ticket.getCustomer());
    }

    @Test
    void settersUpdateAllFields() {
        Ticket ticket = new Ticket();
        LocalDate createdAt = LocalDate.of(2026, 12, 20);
        LocalDate closedAt = LocalDate.of(2026, 12, 23);
        Technician technician = new Technician();
        Customer customer = new Customer();

        ticket.setId(10);
        ticket.setCreatedAt(createdAt);
        ticket.setClosedAt(closedAt);
        ticket.setStatus(Status.CLOSED.getCode());
        ticket.setPriority(Priority.MEDIUM.getCode());
        ticket.setTitle("Updated title");
        ticket.setObservation("Updated observation");
        ticket.setTechnician(technician);
        ticket.setCustomer(customer);

        assertEquals(10, ticket.getId());
        assertEquals(createdAt, ticket.getCreatedAt());
        assertEquals(closedAt, ticket.getClosedAt());
        assertEquals(Status.CLOSED.getCode(), ticket.getStatus());
        assertEquals(Priority.MEDIUM.getCode(), ticket.getPriority());
        assertEquals("Updated title", ticket.getTitle());
        assertEquals("Updated observation", ticket.getObservation());
        assertSame(technician, ticket.getTechnician());
        assertSame(customer, ticket.getCustomer());
    }

    @Test
    void statusAndPriorityCanBeChangedThroughCodes() {
        Ticket ticket = new Ticket();

        ticket.setStatus(Status.OPEN.getCode());
        ticket.setPriority(Priority.LOW.getCode());
        assertEquals(Status.OPEN, Status.toEnum(ticket.getStatus()));
        assertEquals(Priority.LOW, Priority.toEnum(ticket.getPriority()));

        ticket.setStatus(Status.CLOSED.getCode());
        ticket.setPriority(Priority.HIGH.getCode());
        assertEquals(Status.CLOSED, Status.toEnum(ticket.getStatus()));
        assertEquals(Priority.HIGH, Priority.toEnum(ticket.getPriority()));
    }

    @Test
    void equalsAndHashCodeUseOnlyId() {
        Ticket first = new Ticket();
        first.setId(10);
        first.setTitle("First title");

        Ticket second = new Ticket();
        second.setId(10);
        second.setTitle("Second title");
        second.setStatus(Status.CLOSED.getCode());

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equalsReturnsFalseForDifferentIdNullAndOtherClass() {
        Ticket first = new Ticket();
        first.setId(10);

        Ticket second = new Ticket();
        second.setId(11);

        assertNotEquals(first, second);
        assertNotEquals(first, null);
        assertNotEquals(first, "ticket");
    }

    @Test
    void equalsReturnsTrueForSameInstanceAndNullIds() {
        Ticket first = new Ticket();
        Ticket second = new Ticket();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
