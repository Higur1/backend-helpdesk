package io.github.higur.helpdesk.resources.exceptions;

import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import javax.servlet.http.HttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ResourceExceptionHandlerTest {

    private ResourceExceptionHandler handler;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new ResourceExceptionHandler();
    }

    @Test
    void objectNotFoundReturns404WithStandardError() {
        when(request.getRequestURI()).thenReturn("/customers/99");

        ResponseEntity<StandardError> response = handler.objectNotFoundException(
                new ObjectNotFoundException("Object Not Found!"),
                request
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Object Not Found", response.getBody().getError());
        assertEquals("Object Not Found!", response.getBody().getMessage());
        assertEquals("/customers/99", response.getBody().getPath());
        verify(request).getRequestURI();
    }

    @Test
    void validationErrorsReturns400WithFieldMessages() throws Exception {
        when(request.getRequestURI()).thenReturn("/customers");

        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "customerRequestDTO");
        bindingResult.addError(new FieldError("customerRequestDTO", "name", "name is required"));
        bindingResult.addError(new FieldError("customerRequestDTO", "email", "Invalid Email"));

        MethodParameter methodParameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", String.class),
                0
        );
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(methodParameter, bindingResult);

        ResponseEntity<StandardError> response = handler.validationErrors(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Conflict fields", response.getBody().getError());
        assertEquals("Validation error", response.getBody().getMessage());
        assertEquals("/customers", response.getBody().getPath());

        ValidationError validationError = (ValidationError) response.getBody();
        assertEquals(2, validationError.getErrors().size());
        assertEquals("name", validationError.getErrors().get(0).getFieldName());
        assertEquals("name is required", validationError.getErrors().get(0).getMessage());
        assertEquals("email", validationError.getErrors().get(1).getFieldName());
        assertEquals("Invalid Email", validationError.getErrors().get(1).getMessage());
        verify(request).getRequestURI();
    }

    @Test
    void customDataIntegrityViolationReturns400WithExceptionMessage() {
        when(request.getRequestURI()).thenReturn("/customers/1");

        ResponseEntity<StandardError> response = handler.handleDataIntegrityViolation(
                new io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException("Already exists: CPF"),
                request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Data Violation", response.getBody().getError());
        assertEquals("Already exists: CPF", response.getBody().getMessage());
        assertEquals("/customers/1", response.getBody().getPath());
        verify(request).getRequestURI();
    }

    @Test
    void springDataIntegrityViolationReturns400WithDefaultMessage() {
        when(request.getRequestURI()).thenReturn("/technicians/1");

        ResponseEntity<StandardError> response = handler.handleDataIntegrityViolation(
                new org.springframework.dao.DataIntegrityViolationException("foreign key constraint fails"),
                request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Data Violation", response.getBody().getError());
        assertEquals("Cannot delete technician with associated tickets", response.getBody().getMessage());
        assertEquals("/technicians/1", response.getBody().getPath());
        verify(request).getRequestURI();
    }

    @SuppressWarnings("unused")
    private void dummyMethod(String value) {
    }
}
