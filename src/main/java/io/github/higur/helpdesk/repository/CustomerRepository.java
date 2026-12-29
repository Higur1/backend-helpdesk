package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Page<Customer> findByActiveAndNameContainingIgnoreCase(boolean active, String name, Pageable pageable);
    Optional<Customer> findByCpf(String cpf);
}
