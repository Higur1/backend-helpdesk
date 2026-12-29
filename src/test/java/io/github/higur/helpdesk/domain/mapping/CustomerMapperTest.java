package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomerMapperTest {

    private final CustomerMapper mapper = new CustomerMapper();

    @Test
    void toDtoCopiesAllResponseFields() {
        Customer customer = createCustomer();
        customer.addProfile(Profile.ADMIN);

        CustomerResponseDTO result = mapper.toDTO(customer);

        assertEquals(1, result.getId());
        assertEquals("Customer", result.getName());
        assertEquals("***.***.***-44", result.getCpf());
        assertEquals("customer@email.com", result.getEmail());
        assertEquals(Set.of(Profile.CUSTOMER, Profile.ADMIN), result.getProfiles());
        assertEquals(LocalDate.of(2026, 12, 22), result.getCreatedAt());
        assertTrue(result.getActive());
    }

    @Test
    void toEntityCopiesRequestFieldsAndKeepsCustomerProfile() {
        CustomerRequestDTO request = createRequest();

        Customer result = mapper.toEntity(request);

        assertNull(result.getId());
        assertEquals("Updated Customer", result.getName());
        assertEquals("99988877766", result.getCpf());
        assertEquals("updated@email.com", result.getEmail());
        assertEquals("new-password", result.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), result.getProfiles());
    }

    @Test
    void toEntityWithoutRequestProfilesAddsCustomerProfile() {
        CustomerRequestDTO request = createRequest();

        Customer result = mapper.toEntity(request);

        assertEquals(Set.of(Profile.CUSTOMER), result.getProfiles());
    }

    @Test
    void updateFromDtoChangesOnlyName() {
        Customer customer = createCustomer();
        customer.addProfile(Profile.ADMIN);
        List<Ticket> tickets = List.of(new Ticket());
        customer.setTickets(tickets);
        CustomerUpdateDTO update = createUpdate();

        mapper.updateFromDTO(customer, update);

        assertEquals("Updated Customer", customer.getName());
        assertEquals("Finance", customer.getDepartment());
        assertEquals("11999998888", customer.getPhone());
        assertEquals("Building A, 2nd floor", customer.getWorkplace());
        assertEquals("11122233344", customer.getCpf());
        assertEquals("customer@email.com", customer.getEmail());
        assertEquals(1, customer.getId());
        assertEquals("encoded-password", customer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER, Profile.ADMIN), customer.getProfiles());
        assertEquals(LocalDate.of(2026, 12, 22), customer.getCreatedAt());
        assertSame(tickets, customer.getTickets());
    }

    private Customer createCustomer() {
        Customer customer = new Customer(
                1,
                "Customer",
                "11122233344",
                "customer@email.com",
                "encoded-password"
        );
        customer.setCreatedAt(LocalDate.of(2026, 12, 22));
        return customer;
    }

    private CustomerRequestDTO createRequest() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("Updated Customer");
        request.setCpf("99988877766");
        request.setEmail("updated@email.com");
        request.setPassword("new-password");
        request.setCreatedAt(LocalDate.of(2026, 12, 23));
        return request;
    }

    private CustomerUpdateDTO createUpdate() {
        CustomerUpdateDTO update = new CustomerUpdateDTO();
        update.setName("Updated Customer");
        update.setDepartment("Finance");
        update.setPhone("11999998888");
        update.setWorkplace("Building A, 2nd floor");
        return update;
    }
}
