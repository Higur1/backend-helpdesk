package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.TicketComment;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCommentRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCommentResponseDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.TicketCommentRepository;
import io.github.higur.helpdesk.repository.TicketRepository;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketCommentService {

    private final TicketCommentRepository commentRepository;

    private final TicketRepository ticketRepository;

    private final AuthenticatedPersonService authenticatedPersonService;

    public TicketCommentService(TicketCommentRepository commentRepository, TicketRepository ticketRepository, AuthenticatedPersonService authenticatedPersonService) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.authenticatedPersonService = authenticatedPersonService;
    }

    public TicketCommentResponseDTO save(Integer ticketId, TicketCommentRequestDTO dto){
        Ticket ticket = findVisibleTicket(ticketId);
        if (Status.CLOSED.getCode().equals(ticket.getStatus())){
            throw new DataIntegrityViolationException("Closed ticket does not accept comments");
        }
        Person author = authenticatedPersonService.current();
        TicketComment comment = new TicketComment(dto.getText(), ticket, author);
        return new TicketCommentResponseDTO(commentRepository.save(comment));
    }

    public List<TicketCommentResponseDTO> findByTicket(Integer ticketId){
        findVisibleTicket(ticketId);
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(TicketCommentResponseDTO::new)
                .collect(Collectors.toList());
    }

    private Ticket findVisibleTicket(Integer ticketId){
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ObjectNotFoundException("Ticket Not Found!"));
        Person current = authenticatedPersonService.current();
        if(isCustomerOnly(current) && !ticket.getCustomer().getId().equals(current.getId())){
            throw new ObjectNotFoundException("Ticket Not Found");
        }
        return ticket;
    }

    private boolean isCustomerOnly(Person person){
        return person.getProfiles().contains(Profile.CUSTOMER)
                && !person.getProfiles().contains(Profile.ADMIN)
                && !person.getProfiles().contains(Profile.TECHNICIAN);
    }
}
