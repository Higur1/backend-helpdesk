package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.springframework.stereotype.Component;

@Component
public class CustomerValidation {

    private final PersonRepository personRepository;

    private final CustomerRepository customerRepository;

    public CustomerValidation(PersonRepository personRepository, CustomerRepository customerRepository) {
        this.personRepository = personRepository;
        this.customerRepository = customerRepository;
    }

    public boolean cpfExists(PersonIdentity personIdentity, Integer id) {
        return personRepository
                .findByCpf(IdentityNormalizer.cpf(personIdentity.getCpf()))
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public boolean emailExists(PersonIdentity data, Integer id) {
        return personRepository
                .findByEmail(data.getEmail())
                .filter(found -> id == null || !id.equals(found.getId()))
                .isPresent();
    }

    public boolean haveATicketOpenOrProceeding(Customer customer) {
        return customerRepository.findById(customer.getId())
                .map(found -> found.getTickets()
                        .stream()
                        .anyMatch(ticket -> ticket.getStatus().equals(Status.OPEN.getCode())
                                || ticket.getStatus().equals(Status.PROCEEDING.getCode())))
                .orElse(false);
    }
}
