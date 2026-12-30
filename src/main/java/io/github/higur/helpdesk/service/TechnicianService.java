package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianSummaryDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.mapping.TechnicianMapper;
import io.github.higur.helpdesk.domain.validator.TechnicianValidator;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TechnicianService {
    private final TechnicianRepository technicianRepository;

    private final TechnicianMapper mapper;

    private final TechnicianValidator validator;

    private final BCryptPasswordEncoder passwordEncoder;

    public TechnicianService(TechnicianRepository technicianRepository, TechnicianMapper mapper, TechnicianValidator validator, BCryptPasswordEncoder passwordEncoder) {
        this.technicianRepository = technicianRepository;
        this.mapper = mapper;
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
    }

    public TechnicianResponseDTO find(Integer id) {
        return new TechnicianResponseDTO(
                technicianRepository.findById(id)
                        .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"))
        );
    }

    public Page<TechnicianResponseDTO> findAll(boolean active, String search, Pageable pageable) {
        return technicianRepository.findByActiveAndNameContainingIgnoreCase(active, search == null ? "" : search, pageable).map(mapper::toDTO);
    }

    @Cacheable(value = "technicians", key = "'summary'")
    public List<TechnicianSummaryDTO> findAllSummary() {
        return technicianRepository.findByActive(true).stream()
                .map(technician -> new TechnicianSummaryDTO(technician.getId(), technician.getName()))
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "technicians", allEntries = true)
    @Transactional
    public TechnicianResponseDTO save(TechnicianRequestDTO technicianRequestDTO) {
        validateProfiles(technicianRequestDTO.getProfiles());
        List<String> conflicts = collectConflicts(technicianRequestDTO, null);
        if (!conflicts.isEmpty()) {
            throw new DataIntegrityViolationException("Already exists: " + String.join(" and ", conflicts));
        }
        technicianRequestDTO.setPassword(passwordEncoder.encode(technicianRequestDTO.getPassword()));
        Technician technician = mapper.toEntity(technicianRequestDTO);
        return mapper.toDTO(technicianRepository.save(technician));
    }

    @CacheEvict(value = "technicians", allEntries = true)
    public TechnicianResponseDTO update(Integer id, TechnicianUpdateDTO technicianUpdateDTO) {
        Technician oldTechnician = technicianRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));

        validateProfiles(technicianUpdateDTO.getProfiles());
        Set<Profile> profiles = technicianUpdateDTO.getProfiles().stream().map(Profile::toEnum).collect(Collectors.toSet());
        profiles.add(Profile.TECHNICIAN);
        oldTechnician.setProfiles(profiles);
        mapper.updateFromDTO(oldTechnician, technicianUpdateDTO);

        return mapper.toDTO(technicianRepository.save(oldTechnician));
    }

    @CacheEvict(value = "technicians", allEntries = true)
    public void correctCpf(Integer id, String cpf) {
        Technician technician = technicianRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));
        if (!technician.getCpf().equals(cpf)
                && technicianRepository.findByCpf(IdentityNormalizer.cpf(cpf)).isPresent()) {
            throw new DataIntegrityViolationException("Already exists: CPF");
        }
        technician.setCpf(cpf);
        technicianRepository.save(technician);
    }

    @CacheEvict(value = "technicians", allEntries = true)
    public void reactivate(Integer id) {
        Technician technician = technicianRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));
        technician.setActive(true);
        technicianRepository.save(technician);
    }

    @CacheEvict(value = "technicians", allEntries = true)
    public void delete(Integer id) {
        Technician technician = technicianRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Object Not Found"));
        if (validator.haveATicketOpenOrProceeding(technician)){
            throw new DataIntegrityViolationException("Is not possible delete technician with tickets OPEN or PROCEEDING");
        }
        technician.setActive(false);
        technicianRepository.save(technician);
    }

    private void validateProfiles(Set<Integer> profiles) {
        if (profiles.contains(Profile.CUSTOMER.getCode())) {
            throw new DataIntegrityViolationException("Technician cannot have CUSTOMER profile");
        }
    }

    private List<String> collectConflicts(PersonIdentity data, Integer id) {
        return Stream.of(
                data.getCpf() != null && validator.cpfExists(data, id) ? "CPF" : null,
                data.getEmail() != null && validator.emailExists(data, id) ? "EMAIL" : null
        ).filter(Objects::nonNull).collect(Collectors.toList());
    }

}