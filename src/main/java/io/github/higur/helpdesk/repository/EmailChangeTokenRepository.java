package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.EmailChangeToken;
import io.github.higur.helpdesk.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmailChangeTokenRepository extends JpaRepository<EmailChangeToken, Integer> {
    Optional<EmailChangeToken> findByTokenHash(String tokenHash);
    List<EmailChangeToken> findByPersonAndUsedAtIsNull(Person person);
}
