package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.dtos.ticketDTO.*;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.service.TicketCommentService;
import io.github.higur.helpdesk.service.TicketService;
import javax.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketResources {

    private final TicketService ticketService;

    private final TicketCommentService ticketCommentService;

    public TicketResources(TicketService ticketService, TicketCommentService ticketCommentService) {
        this.ticketService = ticketService;
        this.ticketCommentService = ticketCommentService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponseDTO> find(@PathVariable Integer id) {
        return ResponseEntity.ok().body(ticketService.findById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @GetMapping
    public ResponseEntity<Page<TicketResponseDTO>> findAll(@RequestParam(name = "search", required = false) String search, @RequestParam(name = "status", required = false) Status status, @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().body(ticketService.findAll(search, status, pageable));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<TicketResponseDTO> save(@Valid @RequestBody TicketRequestDTO ticketRequestDTO) {
        TicketResponseDTO save = ticketService.save(ticketRequestDTO);
        return ResponseEntity.created(
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(save.getId()).toUri()).body(save);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/{id}")
    public ResponseEntity<TicketResponseDTO> updateAsCustomer(@PathVariable Integer id, @Valid @RequestBody TicketCustomerUpdateDTO dto) {
        return ResponseEntity.ok().body(ticketService.updateAsCustomer(id, dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @PutMapping("/{id}")
    public ResponseEntity<TicketResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody TicketRequestDTO ticketRequestDTO) {
        return ResponseEntity.ok().body(ticketService.update(id, ticketRequestDTO));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @PostMapping("/{id}/comments")
    public ResponseEntity<TicketCommentResponseDTO> saveComment(@PathVariable Integer id, @Valid @RequestBody TicketCommentRequestDTO dto){
        TicketCommentResponseDTO save = ticketCommentService.save(id, dto);
        return ResponseEntity.created(
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{commentId}")
                        .buildAndExpand(save.getId()).toUri()).body(save);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<TicketCommentResponseDTO>> findComments(@PathVariable Integer id){
        return ResponseEntity.ok().body(ticketCommentService.findByTicket(id));
    }
}
