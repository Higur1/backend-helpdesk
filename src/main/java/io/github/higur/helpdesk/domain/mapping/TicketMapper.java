package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketResponseDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TicketMapper {

    public TicketResponseDTO toDto(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO(
                ticket.getId(),
                ticket.getCreatedAt(),
                ticket.getClosedAt(),
                Status.toEnum(ticket.getStatus()),
                ticket.getTitle(),
                ticket.getObservation(),
                ticket.getTechnician().getId(),
                ticket.getTechnician().getName(),
                ticket.getCustomer().getId(),
                ticket.getCustomer().getName(),
                Priority.toEnum(ticket.getPriority())
        );
        dto.setCategory(ticket.getCategory());
        dto.setDueAt(ticket.getDueAt());
        dto.setOverdue(ticket.isOverdue());
        return dto;
    }

    public Ticket toEntity(TicketRequestDTO ticketRequestDTO, Customer customer, Technician technician) {
        Ticket ticket = new Ticket(
                LocalDate.now(),
                ticketRequestDTO.getStatus() == Status.CLOSED ? LocalDate.now() : null,
                ticketRequestDTO.getStatus().getCode(),
                ticketRequestDTO.getTitle(),
                ticketRequestDTO.getObservation(),
                technician,
                customer,
                ticketRequestDTO.getPriority().getCode()
        );
        ticket.setCategory(ticketRequestDTO.getCategory());
        ticket.setDueAt(LocalDate.now().plusDays(slaDays(ticketRequestDTO.getPriority())));
        return ticket;
    }

    public Ticket updateEntity(Ticket ticket, TicketRequestDTO ticketRequestDTO, Customer customer, Technician technician) {
        ticket.setStatus(ticketRequestDTO.getStatus().getCode());
        ticket.setTitle(ticketRequestDTO.getTitle());
        ticket.setObservation(ticketRequestDTO.getObservation());
        ticket.setPriority(ticketRequestDTO.getPriority().getCode());
        ticket.setCategory(ticketRequestDTO.getCategory());
        ticket.setCustomer(customer);
        ticket.setTechnician(technician);

        return ticket;
    }

    private long slaDays(Priority priority) {
        if (priority == Priority.HIGH) {
            return 1;
        }
        if (priority == Priority.MEDIUM) {
            return 3;
        }
        return 7;
    }
}

