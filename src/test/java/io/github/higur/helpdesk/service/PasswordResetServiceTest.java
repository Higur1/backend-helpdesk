package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.PasswordResetToken;
import io.github.higur.helpdesk.repository.PasswordResetTokenRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.mail.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PasswordResetServiceTest {

    @InjectMocks
    private PasswordResetService passwordResetService;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    void requestResetForUnknownEmailDoesNothing() {
        when(personRepository.findByEmail("nobody@email.com")).thenReturn(Optional.empty());

        passwordResetService.requestReset("nobody@email.com");

        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    void requestResetStoresOnlyTheHashAndEmailsTheToken() {
        ReflectionTestUtils.setField(passwordResetService, "frontendUrl", "http://localhost:4200");
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded");
        when(personRepository.findByEmail("customer@email.com")).thenReturn(Optional.of(customer));
        when(tokenRepository.findByPersonAndUsedAtIsNull(customer)).thenReturn(List.of());

        passwordResetService.requestReset("customer@email.com");

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).send(eq("customer@email.com"), anyString(), bodyCaptor.capture());
        String body = bodyCaptor.getValue();
        String token = body.substring(body.indexOf("token=") + 6, body.indexOf("\n", body.indexOf("token=")));
        assertEquals(64, tokenCaptor.getValue().getTokenHash().length());
        assertNotEquals(token, tokenCaptor.getValue().getTokenHash());
        assertTrue(tokenCaptor.getValue().getExpiresAt().isAfter(LocalDateTime.now().plusMinutes(29)));
    }

    @Test
    void resetPasswordWithValidTokenEncodesAndConsumesToken() throws Exception {
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded");
        PasswordResetToken resetToken = new PasswordResetToken(hash("raw-token"), customer, LocalDateTime.now().plusMinutes(10));
        when(tokenRepository.findByTokenHash(hash("raw-token"))).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded");
        when(tokenRepository.findByPersonAndUsedAtIsNull(customer)).thenReturn(List.of(resetToken));

        passwordResetService.resetPassword("raw-token", "new-password");

        assertEquals("new-encoded", customer.getPassword());
        assertTrue(resetToken.getUsedAt() != null);
        verify(personRepository).save(customer);
    }

    @Test
    void resetPasswordWithExpiredTokenThrowsGenericError() throws Exception {
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded");
        PasswordResetToken resetToken = new PasswordResetToken(hash("raw-token"), customer, LocalDateTime.now().minusMinutes(1));
        when(tokenRepository.findByTokenHash(hash("raw-token"))).thenReturn(Optional.of(resetToken));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> passwordResetService.resetPassword("raw-token", "new-password")
        );

        assertEquals("Invalid or expired token", exception.getMessage());
        verify(personRepository, never()).save(any());
    }

    private String hash(String token) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashed = digest.digest(token.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hashed) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
