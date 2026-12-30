package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketCustomerUpdateDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketResponseDTO;
import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.domain.mapping.TicketMapper;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import io.github.higur.helpdesk.repository.TicketRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    private final TicketMapper mapper;

    private final TechnicianRepository technicianRepository;

    private final CustomerRepository customerRepository;

    private final AuthenticatedPersonService authenticatedPersonService;

    public TicketService(TicketRepository ticketRepository, TicketMapper mapper, TechnicianRepository technicianRepository, CustomerRepository customerRepository, AuthenticatedPersonService authenticatedPersonService) {
        this.ticketRepository = ticketRepository;
        this.mapper = mapper;
        this.technicianRepository = technicianRepository;
        this.customerRepository = customerRepository;
        this.authenticatedPersonService = authenticatedPersonService;
    }

    public TicketResponseDTO findById(Integer id) {
        Ticket ticket = ticketRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Ticket Not Found!"));
        Person current = authenticatedPersonService.current();
        if (current.isCustomerOnly() && !ticket.getCustomer().getId().equals(current.getId())) {
            throw new ObjectNotFoundException("Ticket Not Found!");
        }
        return mapper.toDto(ticket);
    }

    public Page<TicketResponseDTO> findAll(String search, Status status, Pageable pageable) {
        Person current = authenticatedPersonService.current();
        String title = search == null ? "" : search;
        Page<Ticket> tickets;
        if (status == null) {
            tickets = current.isCustomerOnly()
                    ? ticketRepository.findByCustomerIdAndTitleContainingIgnoreCase(current.getId(), title, pageable)
                    : ticketRepository.findByTitleContainingIgnoreCase(title, pageable);
        } else {
            tickets = current.isCustomerOnly()
                    ? ticketRepository.findByCustomerIdAndStatusAndTitleContainingIgnoreCase(current.getId(), status.getCode(), title, pageable)
                    : ticketRepository.findByStatusAndTitleContainingIgnoreCase(status.getCode(), title, pageable);
        }
        return tickets.map(mapper::toDto);
    }

    public TicketResponseDTO save(TicketRequestDTO ticketRequestDTO) {
        return mapper.toDto(ticketRepository.save((searchCustomerAndTechnician(ticketRequestDTO))));
    }

    public TicketResponseDTO updateAsCustomer(Integer id, TicketCustomerUpdateDTO dto) {
        Ticket ticket = ticketRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Ticket Not Found!"));
        Person current = authenticatedPersonService.current();
        if (!ticket.getCustomer().getId().equals(current.getId())) {
            throw new ObjectNotFoundException("Ticket Not Found!");
        }
        if (!Status.OPEN.getCode().equals(ticket.getStatus())) {
            throw new DataIntegrityViolationException("Ticket can only be edited while open");
        }
        ticket.setTitle(dto.getTitle());
        ticket.setObservation(dto.getObservation());
        return mapper.toDto(ticketRepository.save(ticket));
    }

    public TicketResponseDTO update(Integer id, TicketRequestDTO ticketRequestDTO) {
        Ticket ticketById = ticketRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Ticket Not Found"));
        Customer customerById = customerRepository.findById(ticketRequestDTO.getCustomerId()).orElseThrow(() -> new ObjectNotFoundException("Customer not found"));
        Technician technicianById = technicianRepository.findById(ticketRequestDTO.getTechnicianId()).orElseThrow(() -> new ObjectNotFoundException("Technician not found"));
        validateActive(customerById, technicianById);
        Ticket ticket = mapper.updateEntity(statusChange(ticketById, ticketRequestDTO), ticketRequestDTO, customerById, technicianById);

        return mapper.toDto(ticketRepository.save(ticket));
    }

    private void validateActive(Customer customer, Technician technician) {
        if (!customer.getActive()) {
            throw new DataIntegrityViolationException("Customer is deactivated");
        }
        if (!technician.getActive()) {
            throw new DataIntegrityViolationException("Technician is deactivated");
        }
    }

    private Ticket statusChange(Ticket ticketById, TicketRequestDTO ticketRequestDTO){
        if (Status.CLOSED.getCode().equals(ticketById.getStatus())
                && !Status.CLOSED.getCode().equals(ticketRequestDTO.getStatus().getCode())) {
            throw new DataIntegrityViolationException("Closed ticket cannot be reopened");
        }
        if(!ticketById.getStatus().equals(ticketRequestDTO.getStatus().getCode())){
            ticketById.setClosedAt(ticketRequestDTO.getStatus() == Status.CLOSED ? LocalDate.now() : null);
        }
        return ticketById;
    }
    private Ticket searchCustomerAndTechnician(TicketRequestDTO ticketRequestDTO) {
        Person current = authenticatedPersonService.current();
        Integer customerId = current.isCustomerOnly() ? current.getId() : ticketRequestDTO.getCustomerId();
        if (customerId == null) {
            throw new DataIntegrityViolationException("Customer id is a required field");
        }
        Customer customerById = customerRepository.findById(customerId).orElseThrow(() -> new ObjectNotFoundException("Customer Not Found"));
        Technician technicianById = technicianRepository.findById(ticketRequestDTO.getTechnicianId()).orElseThrow(() -> new ObjectNotFoundException("Technician Not Found"));
        validateActive(customerById, technicianById);

        return mapper.toEntity(ticketRequestDTO, customerById, technicianById);
    }
}
