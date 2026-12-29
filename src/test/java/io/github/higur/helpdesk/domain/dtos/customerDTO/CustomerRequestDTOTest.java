package io.github.higur.helpdesk.domain.dtos.customerDTO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomerRequestDTOTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void validCustomerHasNoViolations() {
        Set<ConstraintViolation<CustomerRequestDTO>> violations = validator.validate(createValidRequest());

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankNameIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setName("");

        assertViolation(request, "name", "name is required");
    }

    @Test
    void blankCpfIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setCpf("");

        assertViolation(request, "cpf", "cpf is required");
    }

    @Test
    void invalidCpfIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setCpf("123.456.789-00");

        assertViolation(request, "cpf", "Invalid CPF");
    }

    @Test
    void blankEmailIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setEmail("");

        assertViolation(request, "email", "email is required");
    }

    @Test
    void invalidEmailIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setEmail("invalid-email");

        assertViolation(request, "email", "Invalid Email");
    }

    @Test
    void blankPasswordIsInvalid() {
        CustomerRequestDTO request = createValidRequest();
        request.setPassword("");

        assertViolation(request, "password", "password is required");
    }

    @Test
    void emptyCustomerReportsAllRequiredFields() {
        Set<ConstraintViolation<CustomerRequestDTO>> violations = validator.validate(new CustomerRequestDTO());

        assertEquals(Set.of("name", "cpf", "email", "password", "department", "phone", "workplace"), fieldsOf(violations));
    }

    private CustomerRequestDTO createValidRequest() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("Customer");
        request.setCpf("606.884.650-48");
        request.setEmail("customer@email.com");
        request.setPassword("raw-password");
        request.setDepartment("Finance");
        request.setPhone("11999998888");
        request.setWorkplace("Building A");
        return request;
    }

    private void assertViolation(CustomerRequestDTO request, String field, String message) {
        Set<ConstraintViolation<CustomerRequestDTO>> violations = validator.validate(request);

        assertTrue(violations.stream().allMatch(
                violation -> field.equals(violation.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(
                violation -> message.equals(violation.getMessage())));
    }

    private Set<String> fieldsOf(Set<ConstraintViolation<CustomerRequestDTO>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
