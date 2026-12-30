package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.IdentityNormalizer;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.repository.PersonRepository;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class PersonIdentityValidator {

    private final PersonRepository personRepository;

    protected PersonIdentityValidator(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public boolean cpfExists(PersonIdentity data, Integer id) {
        return personRepository
                .findByCpf(IdentityNormalizer.cpf(data.getCpf()))
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public boolean emailExists(PersonIdentity data, Integer id) {
        return personRepository
                .findByEmail(IdentityNormalizer.email(data.getEmail()))
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public List<String> collectConflicts(PersonIdentity data, Integer id) {
        return Stream.of(
                data.getCpf() != null && cpfExists(data, id) ? "CPF" : null,
                data.getEmail() != null && emailExists(data, id) ? "EMAIL" : null
        ).filter(Objects::nonNull).collect(Collectors.toList());
    }
}
