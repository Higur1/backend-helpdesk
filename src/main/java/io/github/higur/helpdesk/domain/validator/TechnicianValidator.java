package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import org.springframework.stereotype.Component;

@Component
public class TechnicianValidator {

    private final PersonRepository personRepository;

    private final TechnicianRepository technicianRepository;

    public TechnicianValidator(PersonRepository personRepository, TechnicianRepository technicianRepository) {
        this.personRepository = personRepository;
        this.technicianRepository = technicianRepository;
    }

    public boolean cpfExists(PersonIdentity personIdentity, Integer id) {
        return personRepository
                .findByCpf(IdentityNormalizer.cpf(personIdentity.getCpf()))
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public boolean emailExists(PersonIdentity personIdentity, Integer id) {
        return personRepository
                .findByEmail(IdentityNormalizer.email(personIdentity.getEmail()))
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public boolean haveATicketOpenOrProceeding(Technician technician) {
        return technicianRepository.findById(technician.getId())
                .map(found -> found.getTickets()
                        .stream()
                        .anyMatch(ticket -> ticket.getStatus().equals(Status.OPEN.getCode())
                                || ticket.getStatus().equals(Status.PROCEEDING.getCode())))
                .orElse(false);
    }
}
