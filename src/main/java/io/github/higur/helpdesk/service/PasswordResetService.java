package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.PasswordResetToken;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.repository.PasswordResetTokenRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.security.SecureToken;
import io.github.higur.helpdesk.service.mail.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PasswordResetService {

    private static final long EXPIRATION_MINUTES = 30;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Transactional
    public void requestReset(String email) {
        email = IdentityNormalizer.email(email);
        personRepository.findByEmail(IdentityNormalizer.email(email)).ifPresent(person -> {
            if (!person.getActive()) {
                return;
            }
            invalidateOpenTokens(person);
            String token = SecureToken.generate();
            tokenRepository.save(new PasswordResetToken(
                    SecureToken.hash(token), person, LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES)));
            emailService.send(person.getEmail(), "Reset your Helpdesk password",
                    "Use this link to choose a new password. It expires in 30 minutes and works only once:\n"
                            + frontendUrl + "/reset-password?token=" + token
                            + "\n\nIf you did not ask for this, ignore this email.");
        });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByTokenHash(SecureToken.hash(token))
                .orElseThrow(() -> new DataIntegrityViolationException("Invalid or expired token"));
        if (resetToken.getUsedAt() != null || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new DataIntegrityViolationException("Invalid or expired token");
        }
        Person person = resetToken.getPerson();
        if (!person.getActive()) {
            throw new DataIntegrityViolationException("Invalid or expired token");
        }
        person.setPassword(passwordEncoder.encode(newPassword));
        personRepository.save(person);
        resetToken.setUsedAt(LocalDateTime.now());
        tokenRepository.save(resetToken);
        invalidateOpenTokens(person);
    }

    private void invalidateOpenTokens(Person person) {
        List<PasswordResetToken> openTokens = tokenRepository.findByPersonAndUsedAtIsNull(person);
        openTokens.forEach(open -> open.setUsedAt(LocalDateTime.now()));
        tokenRepository.saveAll(openTokens);
    }

}
