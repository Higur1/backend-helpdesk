package io.github.higur.helpdesk.domain;

import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PersonTest {

    @Test
    void defaultConstructorInitializesCreatedAtAndProfiles() {
        Person person = new Customer();

        assertNull(person.getId());
        assertNull(person.getName());
        assertNull(person.getCpf());
        assertNull(person.getEmail());
        assertNull(person.getPassword());
        assertEquals(LocalDate.now(), person.getCreatedAt());
        assertEquals(Set.of(Profile.CUSTOMER), person.getProfiles());
        assertEquals(Set.of(Profile.CUSTOMER.getCode()), person.getProfilesCode());
    }

    @Test
    void constructorWithIdSetsAllFields() {
        Person person = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded-password");

        assertEquals(1, person.getId());
        assertEquals("Customer", person.getName());
        assertEquals("11122233344", person.getCpf());
        assertEquals("customer@email.com", person.getEmail());
        assertEquals("encoded-password", person.getPassword());
        assertEquals(LocalDate.now(), person.getCreatedAt());
    }

    @Test
    void constructorWithoutIdLeavesIdNullAndSetsOtherFields() {
        Person person = new Customer("Customer", "11122233344", "customer@email.com", "encoded-password");

        assertNull(person.getId());
        assertEquals("Customer", person.getName());
        assertEquals("11122233344", person.getCpf());
        assertEquals("customer@email.com", person.getEmail());
        assertEquals("encoded-password", person.getPassword());
    }

    @Test
    void settersUpdateAllFields() {
        Person person = new Customer();
        LocalDate createdAt = LocalDate.of(2026, 12, 20);

        person.setId(2);
        person.setName("Updated Customer");
        person.setCpf("99988877766");
        person.setEmail("updated@email.com");
        person.setPassword("new-encoded-password");
        person.setCreatedAt(createdAt);

        assertEquals(2, person.getId());
        assertEquals("Updated Customer", person.getName());
        assertEquals("99988877766", person.getCpf());
        assertEquals("updated@email.com", person.getEmail());
        assertEquals("new-encoded-password", person.getPassword());
        assertEquals(createdAt, person.getCreatedAt());
    }

    @Test
    void addProfileWithEnumAddsProfile() {
        Person person = new Customer();

        person.addProfile(Profile.ADMIN);

        assertEquals(Set.of(Profile.CUSTOMER, Profile.ADMIN), person.getProfiles());
        assertTrue(person.getProfilesCode().contains(Profile.ADMIN.getCode()));
    }

    @Test
    void addProfileWithCodeAddsProfile() {
        Person person = new Customer();

        person.addProfile(Profile.TECHNICIAN.getCode());

        assertEquals(Set.of(Profile.CUSTOMER, Profile.TECHNICIAN), person.getProfiles());
        assertTrue(person.getProfilesCode().contains(Profile.TECHNICIAN.getCode()));
    }

    @Test
    void addProfileDoesNotDuplicateExistingProfile() {
        Person person = new Customer();

        person.addProfile(Profile.CUSTOMER);
        person.addProfile(Profile.CUSTOMER.getCode());

        assertEquals(Set.of(Profile.CUSTOMER), person.getProfiles());
        assertEquals(1, person.getProfilesCode().size());
    }

    @Test
    void equalsAndHashCodeUseIdAndCpf() {
        Person first = new Customer(1, "First", "11122233344", "first@email.com", "password");
        Person second = new Customer(1, "Second", "11122233344", "second@email.com", "other-password");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equalsReturnsFalseForDifferentId() {
        Person first = new Customer(1, "Customer", "11122233344", "customer@email.com", "password");
        Person second = new Customer(2, "Customer", "11122233344", "customer@email.com", "password");

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseForDifferentCpf() {
        Person first = new Customer(1, "Customer", "11122233344", "customer@email.com", "password");
        Person second = new Customer(1, "Customer", "99988877766", "customer@email.com", "password");

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseForNullAndDifferentConcreteClass() {
        Person customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "password");
        Person technician = new Technician(1, "Technician", "11122233344", "technician@email.com", "password");

        assertNotEquals(customer, null);
        assertNotEquals(customer, technician);
    }

    @Test
    void equalsReturnsTrueForSameInstanceAndNullIdAndCpf() {
        Person first = new Customer();
        Person second = new Customer();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
