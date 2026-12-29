package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.EmailChangeToken;
import io.github.higur.helpdesk.repository.EmailChangeTokenRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.security.SecureToken;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.mail.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmailChangeServiceTest {

    @InjectMocks
    private EmailChangeService emailChangeService;

    @Mock
    private AuthenticatedPersonService authenticatedPersonService;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private EmailChangeTokenRepository tokenRepository;

    @Mock
    private EmailService emailService;

    @Test
    void requestChangeEmailsNewAddressAndWarnsOldOne() {
        ReflectionTestUtils.setField(emailChangeService, "frontendUrl", "http://localhost:4200");
        Customer customer = new Customer(1, "Customer", "11122233344", "old@email.com", "encoded");
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(personRepository.findByEmail("new@email.com")).thenReturn(Optional.empty());
        when(tokenRepository.findByPersonAndUsedAtIsNull(customer)).thenReturn(List.of());

        emailChangeService.requestChange("new@email.com");

        ArgumentCaptor<EmailChangeToken> tokenCaptor = ArgumentCaptor.forClass(EmailChangeToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        assertEquals("new@email.com", tokenCaptor.getValue().getNewEmail());
        assertEquals(64, tokenCaptor.getValue().getTokenHash().length());
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).send(eq("new@email.com"), anyString(), bodyCaptor.capture());
        String body = bodyCaptor.getValue();
        String token = body.substring(body.indexOf("token=") + 6, body.indexOf("\n", body.indexOf("token=")));
        assertNotEquals(token, tokenCaptor.getValue().getTokenHash());
        verify(emailService).send(eq("old@email.com"), anyString(), anyString());
        assertEquals("old@email.com", customer.getEmail());
    }

    @Test
    void requestChangeToRegisteredEmailThrows() {
        Customer customer = new Customer(1, "Customer", "11122233344", "old@email.com", "encoded");
        Customer other = new Customer(2, "Other", "99988877766", "new@email.com", "encoded");
        when(authenticatedPersonService.current()).thenReturn(customer);
        when(personRepository.findByEmail("new@email.com")).thenReturn(Optional.of(other));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> emailChangeService.requestChange("new@email.com")
        );

        assertEquals("Email already registered", exception.getMessage());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void confirmChangeUpdatesEmailAndConsumesToken() {
        Customer customer = new Customer(1, "Customer", "11122233344", "old@email.com", "encoded");
        EmailChangeToken token = new EmailChangeToken(SecureToken.hash("raw-token"), customer,
                "new@email.com", LocalDateTime.now().plusMinutes(10));
        when(tokenRepository.findByTokenHash(SecureToken.hash("raw-token"))).thenReturn(Optional.of(token));
        when(personRepository.findByEmail("new@email.com")).thenReturn(Optional.empty());
        when(tokenRepository.findByPersonAndUsedAtIsNull(customer)).thenReturn(List.of(token));

        emailChangeService.confirmChange("raw-token");

        assertEquals("new@email.com", customer.getEmail());
        assertTrue(token.getUsedAt() != null);
        verify(personRepository).save(customer);
    }

    @Test
    void confirmChangeWithExpiredTokenThrowsGenericError() {
        Customer customer = new Customer(1, "Customer", "11122233344", "old@email.com", "encoded");
        EmailChangeToken token = new EmailChangeToken(SecureToken.hash("raw-token"), customer,
                "new@email.com", LocalDateTime.now().minusMinutes(1));
        when(tokenRepository.findByTokenHash(SecureToken.hash("raw-token"))).thenReturn(Optional.of(token));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> emailChangeService.confirmChange("raw-token")
        );

        assertEquals("Invalid or expired token", exception.getMessage());
        assertEquals("old@email.com", customer.getEmail());
        verify(personRepository, never()).save(any());
    }
}
