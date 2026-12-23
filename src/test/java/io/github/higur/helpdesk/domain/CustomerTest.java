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

public class CustomerTest {

    @Test
    void defaultConstructorAddsCustomerProfileAndInitializesTickets() {
        Customer customer = new Customer();

        assertNull(customer.getId());
        assertEquals(Set.of(Profile.CUSTOMER), customer.getProfiles());
        assertTrue(customer.getTickets().isEmpty());
    }

    @Test
    void constructorWithIdSetsFieldsAndAddsCustomerProfile() {
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded-password");

        assertEquals(1, customer.getId());
        assertEquals("Customer", customer.getName());
        assertEquals("11122233344", customer.getCpf());
        assertEquals("customer@email.com", customer.getEmail());
        assertEquals("encoded-password", customer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), customer.getProfiles());
        assertTrue(customer.getTickets().isEmpty());
    }

    @Test
    void constructorWithoutIdSetsFieldsAndAddsCustomerProfile() {
        Customer customer = new Customer("Customer", "11122233344", "customer@email.com", "encoded-password");

        assertNull(customer.getId());
        assertEquals("Customer", customer.getName());
        assertEquals("11122233344", customer.getCpf());
        assertEquals("customer@email.com", customer.getEmail());
        assertEquals("encoded-password", customer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), customer.getProfiles());
    }

    @Test
    void constructorWithOtherProfilesStillAddsCustomerProfile() {
        Customer customer = new Customer(
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password",
                Set.of(Profile.ADMIN.getCode(), Profile.TECHNICIAN.getCode())
        );

        assertEquals(
                Set.of(Profile.CUSTOMER, Profile.ADMIN, Profile.TECHNICIAN),
                customer.getProfiles()
        );
    }

    @Test
    void constructorWithCustomerProfileDoesNotDuplicateIt() {
        Customer customer = new Customer(
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password",
                Set.of(Profile.CUSTOMER.getCode())
        );

        assertEquals(Set.of(Profile.CUSTOMER), customer.getProfiles());
        assertEquals(1, customer.getProfilesCode().size());
    }

    @Test
    void constructorWithEmptyProfilesStillAddsCustomerProfile() {
        Customer customer = new Customer(
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password",
                Set.of()
        );

        assertEquals(Set.of(Profile.CUSTOMER), customer.getProfiles());
    }

    @Test
    void setTicketsReplacesTicketList() {
        Customer customer = new Customer();
        Ticket ticket = new Ticket();
        List<Ticket> tickets = List.of(ticket);

        customer.setTickets(tickets);

        assertSame(tickets, customer.getTickets());
        assertEquals(1, customer.getTickets().size());
        assertSame(ticket, customer.getTickets().get(0));
    }

    @Test
    void equalsUsesPersonIdentityAndConcreteClass() {
        Customer first = new Customer(1, "First", "11122233344", "first@email.com", "password");
        Customer second = new Customer(1, "Second", "11122233344", "second@email.com", "other-password");
        Technician technician = new Technician(1, "Technician", "11122233344", "technician@email.com", "password");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, technician);
    }
}
