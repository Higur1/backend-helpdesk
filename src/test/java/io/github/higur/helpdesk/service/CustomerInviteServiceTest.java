package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.CustomerInvite;
import io.github.higur.helpdesk.domain.dtos.authDTO.AcceptInviteDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.repository.CustomerInviteRepository;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.security.SecureToken;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
public class CustomerInviteServiceTest {

    @InjectMocks
    private CustomerInviteService customerInviteService;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerInviteRepository inviteRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    void inviteStoresOnlyTheHashAndEmailsTheToken() {
        ReflectionTestUtils.setField(customerInviteService, "frontendUrl", "http://localhost:4200");
        when(personRepository.findByEmail("new@email.com")).thenReturn(Optional.empty());
        when(inviteRepository.findByEmailAndUsedAtIsNull("new@email.com")).thenReturn(List.of());

        customerInviteService.invite("new@email.com");

        ArgumentCaptor<CustomerInvite> inviteCaptor = ArgumentCaptor.forClass(CustomerInvite.class);
        verify(inviteRepository).save(inviteCaptor.capture());
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).send(eq("new@email.com"), anyString(), bodyCaptor.capture());
        String body = bodyCaptor.getValue();
        String token = body.substring(body.indexOf("token=") + 6, body.indexOf("\n", body.indexOf("token=")));
        assertEquals(64, inviteCaptor.getValue().getTokenHash().length());
        assertNotEquals(token, inviteCaptor.getValue().getTokenHash());
        assertEquals(SecureToken.hash(token), inviteCaptor.getValue().getTokenHash());
    }

    @Test
    void inviteForRegisteredEmailThrows() {
        Customer customer = new Customer(1, "Customer", "11122233344", "customer@email.com", "encoded");
        when(personRepository.findByEmail("customer@email.com")).thenReturn(Optional.of(customer));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerInviteService.invite("customer@email.com")
        );

        assertEquals("Email already registered", exception.getMessage());
        verifyNoInteractions(emailService);
    }

    @Test
    void acceptCreatesCustomerWithCustomerProfileOnly() {
        CustomerInvite invite = new CustomerInvite("new@email.com", SecureToken.hash("raw-token"),
                LocalDateTime.now().plusDays(1));
        AcceptInviteDTO dto = new AcceptInviteDTO();
        dto.setToken("raw-token");
        dto.setName("New Customer");
        dto.setCpf("11122233344");
        dto.setPassword("new-password");
        when(inviteRepository.findByTokenHash(SecureToken.hash("raw-token"))).thenReturn(Optional.of(invite));
        when(personRepository.findByEmail("new@email.com")).thenReturn(Optional.empty());
        when(personRepository.findByCpf("11122233344")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("new-password")).thenReturn("encoded");
        when(inviteRepository.findByEmailAndUsedAtIsNull("new@email.com")).thenReturn(List.of(invite));

        customerInviteService.accept(dto);

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());
        Customer saved = customerCaptor.getValue();
        assertEquals("new@email.com", saved.getEmail());
        assertEquals("encoded", saved.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), saved.getProfiles());
        assertTrue(invite.getUsedAt() != null);
    }

    @Test
    void acceptWithExpiredInviteThrowsGenericError() {
        CustomerInvite invite = new CustomerInvite("new@email.com", SecureToken.hash("raw-token"),
                LocalDateTime.now().minusDays(1));
        AcceptInviteDTO dto = new AcceptInviteDTO();
        dto.setToken("raw-token");
        dto.setName("New Customer");
        dto.setCpf("11122233344");
        dto.setPassword("new-password");
        when(inviteRepository.findByTokenHash(SecureToken.hash("raw-token"))).thenReturn(Optional.of(invite));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerInviteService.accept(dto)
        );

        assertEquals("Invalid or expired invite", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }
}
