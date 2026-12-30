package io.github.higur.helpdesk.security.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedPersonService {

    private final PersonRepository personRepository;

    public AuthenticatedPersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return personRepository.findByEmail(IdentityNormalizer.email(email))
                .orElseThrow(() -> new ObjectNotFoundException("User Not Found!"));
    }

    public boolean currentHasProfile(Profile profile) {
        return current().getProfiles().contains(profile);
    }
}
