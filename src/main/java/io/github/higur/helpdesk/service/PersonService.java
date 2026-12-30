package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person findByEmail(String email) {
        return personRepository.findByEmail(IdentityNormalizer.email(email)).get();
    }
}
