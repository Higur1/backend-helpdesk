package io.github.higur.helpdesk.domain.dtos.technicianDTO;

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

public class TechnicianRequestDTOTest {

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
    void validTechnicianHasNoViolations() {
        Set<ConstraintViolation<TechnicianRequestDTO>> violations = validator.validate(createValidRequest());

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankNameIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setName("");

        assertViolation(request, "name", "name is required");
    }

    @Test
    void blankCpfIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setCpf("");

        assertViolation(request, "cpf", "cpf is required");
    }

    @Test
    void invalidCpfIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setCpf("123.456.789-00");

        assertViolation(request, "cpf", "Invalid CPF");
    }

    @Test
    void blankEmailIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setEmail("");

        assertViolation(request, "email", "email is required");
    }

    @Test
    void invalidEmailIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setEmail("invalid-email");

        assertViolation(request, "email", "Invalid Email");
    }

    @Test
    void blankPasswordIsInvalid() {
        TechnicianRequestDTO request = createValidRequest();
        request.setPassword("");

        assertViolation(request, "password", "password is required");
    }

    @Test
    void emptyTechnicianReportsAllRequiredFields() {
        Set<ConstraintViolation<TechnicianRequestDTO>> violations = validator.validate(new TechnicianRequestDTO());

        assertEquals(Set.of("name", "cpf", "email", "password", "specialty", "phone"), fieldsOf(violations));
    }

    private TechnicianRequestDTO createValidRequest() {
        TechnicianRequestDTO request = new TechnicianRequestDTO();
        request.setName("Technician");
        request.setCpf("606.884.650-48");
        request.setEmail("technician@email.com");
        request.setPassword("raw-password");
        request.setSpecialty("Networks");
        request.setPhone("11999998888");
        return request;
    }

    private void assertViolation(TechnicianRequestDTO request, String field, String message) {
        Set<ConstraintViolation<TechnicianRequestDTO>> violations = validator.validate(request);

        assertTrue(violations.stream().allMatch(
                violation -> field.equals(violation.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(
                violation -> message.equals(violation.getMessage())));
    }

    private Set<String> fieldsOf(Set<ConstraintViolation<TechnicianRequestDTO>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
