package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.EmailChangeToken;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.repository.EmailChangeTokenRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.security.SecureToken;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.mail.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmailChangeService {

    private static final long EXPIRATION_MINUTES = 30;

    private final AuthenticatedPersonService authenticatedPersonService;

    private final PersonRepository personRepository;

    private final EmailChangeTokenRepository tokenRepository;

    private final EmailService emailService;

    public EmailChangeService(AuthenticatedPersonService authenticatedPersonService, PersonRepository personRepository, EmailChangeTokenRepository tokenRepository, EmailService emailService) {
        this.authenticatedPersonService = authenticatedPersonService;
        this.personRepository = personRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Transactional
    public void requestChange(String newEmail) {
        newEmail = IdentityNormalizer.email(newEmail);
        Person person = authenticatedPersonService.current();
        if (person.getEmail().equals(newEmail)) {
            throw new DataIntegrityViolationException("New email is the same as the current one");
        }
        if (personRepository.findByEmail(IdentityNormalizer.email(newEmail)).isPresent()) {
            throw new DataIntegrityViolationException("Email already registered");
        }
        invalidateOpenTokens(person);
        String token = SecureToken.generate();
        tokenRepository.save(new EmailChangeToken(
                SecureToken.hash(token), person, newEmail,
                LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES)));
        emailService.send(newEmail, "Confirm your new Helpdesk email",
                "Use this link to confirm this as your Helpdesk email. It expires in 30 minutes and works only once:\n"
                        + frontendUrl + "/confirm-email-change?token=" + token
                        + "\n\nIf you did not ask for this, ignore this email.");
        emailService.send(person.getEmail(), "Helpdesk email change requested",
                "A change of your Helpdesk email to " + newEmail + " was requested. "
                        + "Your current email stays active until the new one is confirmed. "
                        + "If you did not ask for this, change your password.");
    }

    @Transactional
    public void confirmChange(String token) {
        EmailChangeToken changeToken = tokenRepository.findByTokenHash(SecureToken.hash(token))
                .orElseThrow(() -> new DataIntegrityViolationException("Invalid or expired token"));
        if (changeToken.getUsedAt() != null || changeToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new DataIntegrityViolationException("Invalid or expired token");
        }
        Person person = changeToken.getPerson();
        if (!person.getActive()) {
            throw new DataIntegrityViolationException("Invalid or expired token");
        }
        if (personRepository.findByEmail(IdentityNormalizer.email(changeToken.getNewEmail())).isPresent()) {
            throw new DataIntegrityViolationException("Email already registered");
        }
        person.setEmail(changeToken.getNewEmail());
        personRepository.save(person);
        changeToken.setUsedAt(LocalDateTime.now());
        tokenRepository.save(changeToken);
        invalidateOpenTokens(person);
    }

    private void invalidateOpenTokens(Person person) {
        List<EmailChangeToken> openTokens = tokenRepository.findByPersonAndUsedAtIsNull(person);
        openTokens.forEach(open -> open.setUsedAt(LocalDateTime.now()));
        tokenRepository.saveAll(openTokens);
    }
}
