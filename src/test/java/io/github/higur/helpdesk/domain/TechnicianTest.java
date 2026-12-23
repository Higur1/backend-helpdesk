package io.github.higur.helpdesk.domain;

import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TechnicianTest {

    @Test
    void defaultConstructorAddsTechnicianProfileAndInitializesTickets() {
        Technician technician = new Technician();

        assertNull(technician.getId());
        assertEquals(Set.of(Profile.TECHNICIAN), technician.getProfiles());
        assertTrue(technician.getTickets().isEmpty());
    }

    @Test
    void constructorWithIdSetsFieldsAndAddsTechnicianProfile() {
        Technician technician = new Technician(
                1,
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password"
        );

        assertEquals(1, technician.getId());
        assertEquals("Technician", technician.getName());
        assertEquals("99988877766", technician.getCpf());
        assertEquals("technician@email.com", technician.getEmail());
        assertEquals("encoded-password", technician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN), technician.getProfiles());
        assertTrue(technician.getTickets().isEmpty());
    }

    @Test
    void constructorWithoutIdSetsFieldsAndAddsTechnicianProfile() {
        Technician technician = new Technician(
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password"
        );

        assertNull(technician.getId());
        assertEquals("Technician", technician.getName());
        assertEquals("99988877766", technician.getCpf());
        assertEquals("technician@email.com", technician.getEmail());
        assertEquals("encoded-password", technician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN), technician.getProfiles());
    }

    @Test
    void constructorWithOtherProfilesStillAddsTechnicianProfile() {
        Technician technician = new Technician(
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password",
                Set.of(Profile.ADMIN.getCode(), Profile.CUSTOMER.getCode())
        );

        assertEquals(
                Set.of(Profile.TECHNICIAN, Profile.ADMIN, Profile.CUSTOMER),
                technician.getProfiles()
        );
    }

    @Test
    void constructorWithTechnicianProfileDoesNotDuplicateIt() {
        Technician technician = new Technician(
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password",
                Set.of(Profile.TECHNICIAN.getCode())
        );

        assertEquals(Set.of(Profile.TECHNICIAN), technician.getProfiles());
        assertEquals(1, technician.getProfilesCode().size());
    }

    @Test
    void constructorWithEmptyProfilesStillAddsTechnicianProfile() {
        Technician technician = new Technician(
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password",
                Set.of()
        );

        assertEquals(Set.of(Profile.TECHNICIAN), technician.getProfiles());
    }

    @Test
    void setTicketsReplacesTicketList() {
        Technician technician = new Technician();
        Ticket ticket = new Ticket();
        List<Ticket> tickets = List.of(ticket);

        technician.setTickets(tickets);

        assertSame(tickets, technician.getTickets());
        assertEquals(1, technician.getTickets().size());
        assertSame(ticket, technician.getTickets().get(0));
    }

    @Test
    void equalsUsesPersonIdentityAndConcreteClass() {
        Technician first = new Technician(1, "First", "99988877766", "first@email.com", "password");
        Technician second = new Technician(1, "Second", "99988877766", "second@email.com", "other-password");
        Customer customer = new Customer(1, "Customer", "99988877766", "customer@email.com", "password");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, customer);
    }
}
