package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.dtos.authDTO.CorrectCpfDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.InviteCustomerDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
import io.github.higur.helpdesk.service.CustomerInviteService;
import io.github.higur.helpdesk.service.CustomerService;
import javax.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping(value = "/customers")
public class CustomerResources {

    private final CustomerService customerService;

    private final CustomerInviteService customerInviteService;

    public CustomerResources(CustomerService customerService, CustomerInviteService customerInviteService) {
        this.customerService = customerService;
        this.customerInviteService = customerInviteService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok().body(customerService.find(id));
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TECHNICIAN') and #active)")
    @GetMapping
    public ResponseEntity<Page<CustomerResponseDTO>> findAll(@RequestParam(name = "active", defaultValue = "true") boolean active, @RequestParam(name = "search", required = false) String search, @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().body(customerService.findAll(active, search, pageable));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/invites")
    public ResponseEntity<Void> invite(@Valid @RequestBody InviteCustomerDTO dto) {
        customerInviteService.invite(dto.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> save(@Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        CustomerResponseDTO save = customerService.save(customerRequestDTO);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(save.getId()).toUri()).body(save);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody CustomerUpdateDTO customerUpdateDTO) {
        return ResponseEntity.ok().body(customerService.update(id, customerUpdateDTO));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/cpf")
    public ResponseEntity<Void> correctCpf(@PathVariable Integer id, @Valid @RequestBody CorrectCpfDTO dto) {
        customerService.correctCpf(id, dto.getCpf());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<Void> reactivate(@PathVariable Integer id) {
        customerService.reactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
