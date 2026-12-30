package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.dtos.authDTO.CorrectCpfDTO;

import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianSummaryDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
import io.github.higur.helpdesk.service.TechnicianService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import java.util.List;

@RestController
@PreAuthorize("hasAnyRole('ADMIN')")
@RequestMapping(value = "/technicians")
public class TechnicianResources {

    private final TechnicianService technicianService;

    public TechnicianResources(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'CUSTOMER')")
    @GetMapping(value = "/summary")
    public ResponseEntity<List<TechnicianSummaryDTO>> findAllSummary() {
        return ResponseEntity.ok().body(technicianService.findAllSummary());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<TechnicianResponseDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok().body((technicianService.find(id)));
    }

    @GetMapping
    public ResponseEntity<Page<TechnicianResponseDTO>> findAll(@RequestParam(name = "active", defaultValue = "true") boolean active, @RequestParam(name = "search", required = false) String search, @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().body(technicianService.findAll(active, search, pageable));
    }

    @PostMapping
    public ResponseEntity<TechnicianResponseDTO> save(@Valid @RequestBody TechnicianRequestDTO technicianRequestDTO) {
        TechnicianResponseDTO save = technicianService.save(technicianRequestDTO);
        return ResponseEntity.created(
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(save.getId()).toUri()).body(save);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<TechnicianResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody TechnicianUpdateDTO technicianUpdateDTO) {
        return ResponseEntity.ok().body(technicianService.update(id, technicianUpdateDTO));
    }

    @PatchMapping(value = "/{id}/cpf")
    public ResponseEntity<Void> correctCpf(@PathVariable Integer id, @Valid @RequestBody CorrectCpfDTO dto) {
        technicianService.correctCpf(id, dto.getCpf());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/{id}/reactivate")
    public ResponseEntity<Void> reactivate(@PathVariable Integer id) {
        technicianService.reactivate(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        technicianService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
