package io.github.higur.helpdesk.domain.dtos.ticketDTO;

import io.github.higur.helpdesk.domain.enums.Category;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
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

public class TicketRequestDTOTest {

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
    void validTicketHasNoViolations() {
        Set<ConstraintViolation<TicketRequestDTO>> violations = validator.validate(createValidRequest());

        assertTrue(violations.isEmpty());
    }

    @Test
    void validTicketWithoutObservationHasNoViolations() {
        TicketRequestDTO request = createValidRequest();
        request.setObservation(null);

        Set<ConstraintViolation<TicketRequestDTO>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void nullStatusIsInvalid() {
        TicketRequestDTO request = createValidRequest();
        request.setStatus(null);

        assertViolation(request, "status", "Status is a required field");
    }

    @Test
    void blankTitleIsInvalid() {
        TicketRequestDTO request = createValidRequest();
        request.setTitle("");

        assertViolation(request, "title", "Title is a required field");
    }

    @Test
    void nullTechnicianIdIsInvalid() {
        TicketRequestDTO request = createValidRequest();
        request.setTechnicianId(null);

        assertViolation(request, "technicianId", "Technician id is a required field");
    }

    @Test
    void nullCustomerIdIsValidBecauseCustomerTicketsUseTheLoggedInCustomer() {
        TicketRequestDTO request = createValidRequest();
        request.setCustomerId(null);

        assertEquals(0, validator.validate(request).size());
    }

    @Test
    void nullPriorityIsInvalid() {
        TicketRequestDTO request = createValidRequest();
        request.setPriority(null);

        assertViolation(request, "priority", "Priority is a required field");
    }

    @Test
    void emptyTicketReportsAllRequiredFields() {
        Set<ConstraintViolation<TicketRequestDTO>> violations = validator.validate(new TicketRequestDTO());

        assertEquals(
                Set.of("status", "title", "technicianId", "priority", "category"),
                fieldsOf(violations)
        );
    }

    private TicketRequestDTO createValidRequest() {
        TicketRequestDTO request = new TicketRequestDTO();
        request.setStatus(Status.OPEN);
        request.setTitle("Ticket title");
        request.setObservation("Ticket observation");
        request.setTechnicianId(2);
        request.setCustomerId(1);
        request.setPriority(Priority.MEDIUM);
        request.setCategory(Category.SOFTWARE);
        return request;
    }

    private void assertViolation(TicketRequestDTO request, String field, String message) {
        Set<ConstraintViolation<TicketRequestDTO>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        ConstraintViolation<TicketRequestDTO> violation = violations.iterator().next();
        assertEquals(field, violation.getPropertyPath().toString());
        assertEquals(message, violation.getMessage());
    }

    private Set<String> fieldsOf(Set<ConstraintViolation<TicketRequestDTO>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
