package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import org.springframework.stereotype.Component;

@Component
public class TechnicianValidator extends PersonIdentityValidator {

    private final TechnicianRepository technicianRepository;

    public TechnicianValidator(PersonRepository personRepository, TechnicianRepository technicianRepository) {
        super(personRepository);
        this.technicianRepository = technicianRepository;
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
