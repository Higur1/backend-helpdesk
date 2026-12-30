package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.CustomerInvite;
import io.github.higur.helpdesk.domain.dtos.authDTO.AcceptInviteDTO;
import io.github.higur.helpdesk.repository.CustomerInviteRepository;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.security.SecureToken;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.mail.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerInviteService {

    private static final long EXPIRATION_DAYS = 7;

    private final PersonRepository personRepository;

    private final CustomerRepository customerRepository;

    private final CustomerInviteRepository inviteRepository;

    private final EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder;

    public CustomerInviteService(PersonRepository personRepository, CustomerRepository customerRepository, CustomerInviteRepository inviteRepository, EmailService emailService, BCryptPasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.customerRepository = customerRepository;
        this.inviteRepository = inviteRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Transactional
    public void invite(String email) {
        email = IdentityNormalizer.email(email);
        if (personRepository.findByEmail(IdentityNormalizer.email(email)).isPresent()) {
            throw new DataIntegrityViolationException("Email already registered");
        }
        invalidateOpenInvites(email);
        String token = SecureToken.generate();
        inviteRepository.save(new CustomerInvite(
                email, SecureToken.hash(token), LocalDateTime.now().plusDays(EXPIRATION_DAYS)));
        emailService.send(email, "Your Helpdesk account invite",
                "Use this link to create your Helpdesk account. It expires in 7 days and works only once:\n"
                        + frontendUrl + "/accept-invite?token=" + token
                        + "\n\nIf you were not expecting this invite, ignore this email.");
    }

    @Transactional
    @CacheEvict(value = "customers", allEntries = true)
    public void accept(AcceptInviteDTO dto) {
        CustomerInvite invite = inviteRepository.findByTokenHash(SecureToken.hash(dto.getToken()))
                .orElseThrow(() -> new DataIntegrityViolationException("Invalid or expired invite"));
        if (invite.getUsedAt() != null || invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new DataIntegrityViolationException("Invalid or expired invite");
        }
        if (personRepository.findByEmail(IdentityNormalizer.email(invite.getEmail())).isPresent()) {
            throw new DataIntegrityViolationException("Email already registered");
        }
        if (personRepository.findByCpf(IdentityNormalizer.cpf(dto.getCpf())).isPresent()) {
            throw new DataIntegrityViolationException("CPF already registered");
        }
        Customer customer = new Customer(dto.getName(), dto.getCpf(), invite.getEmail(),
                passwordEncoder.encode(dto.getPassword()));
        customer.setDepartment(dto.getDepartment());
        customer.setPhone(dto.getPhone());
        customer.setWorkplace(dto.getWorkplace());
        customerRepository.save(customer);
        invite.setUsedAt(LocalDateTime.now());
        inviteRepository.save(invite);
        invalidateOpenInvites(invite.getEmail());
    }

    private void invalidateOpenInvites(String email) {
        List<CustomerInvite> openInvites = inviteRepository.findByEmailAndUsedAtIsNull(email);
        openInvites.forEach(open -> open.setUsedAt(LocalDateTime.now()));
        inviteRepository.saveAll(openInvites);
    }
}
