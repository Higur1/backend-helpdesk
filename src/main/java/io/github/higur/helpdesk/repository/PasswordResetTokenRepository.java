package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.PasswordResetToken;
import io.github.higur.helpdesk.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    List<PasswordResetToken> findByPersonAndUsedAtIsNull(Person person);
}
