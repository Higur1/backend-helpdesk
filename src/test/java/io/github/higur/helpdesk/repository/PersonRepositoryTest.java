package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.Technician;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:person_repository_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.show-sql=false",
        "jwt.secret=test-secret",
        "jwt.expiration=3600000"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByCpfWithExistingCustomerCpfReturnsCustomer() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByCpf("11122233344");

        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof Customer);
        assertEquals("Customer", result.get().getName());
        assertEquals("customer@email.com", result.get().getEmail());
    }

    @Test
    void findByCpfWithExistingTechnicianCpfReturnsTechnician() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByCpf("99988877766");

        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof Technician);
        assertEquals("Technician", result.get().getName());
        assertEquals("technician@email.com", result.get().getEmail());
    }

    @Test
    void findByCpfWithNonExistingCpfReturnsEmpty() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByCpf("00000000000");

        assertFalse(result.isPresent());
    }

    @Test
    void findByEmailWithExistingCustomerEmailReturnsCustomer() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByEmail("customer@email.com");

        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof Customer);
        assertEquals("Customer", result.get().getName());
        assertEquals("11122233344", result.get().getCpf());
    }

    @Test
    void findByEmailWithExistingTechnicianEmailReturnsTechnician() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByEmail("technician@email.com");

        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof Technician);
        assertEquals("Technician", result.get().getName());
        assertEquals("99988877766", result.get().getCpf());
    }

    @Test
    void findByEmailWithNonExistingEmailReturnsEmpty() {
        saveCustomerAndTechnician();

        Optional<Person> result = personRepository.findByEmail("missing@email.com");

        assertFalse(result.isPresent());
    }

    private void saveCustomerAndTechnician() {
        Customer customer = new Customer(
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password"
        );
        Technician technician = new Technician(
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password"
        );

        entityManager.persistAndFlush(customer);
        entityManager.persistAndFlush(technician);
        entityManager.clear();
    }
}
