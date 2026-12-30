package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.springframework.stereotype.Component;

@Component
public class CustomerValidation extends PersonIdentityValidator {

    private final CustomerRepository customerRepository;

    public CustomerValidation(PersonRepository personRepository, CustomerRepository customerRepository) {
        super(personRepository);
        this.customerRepository = customerRepository;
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
