package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    List<Technician> findByActive(boolean active);
    Page<Technician> findByActiveAndNameContainingIgnoreCase(boolean active, String name, Pageable pageable);
    Optional<Technician> findByCpf(String cpf);
}
