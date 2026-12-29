package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    List<Technician> findByActive(boolean active);
    Optional<Technician> findByCpf(String cpf);
}
