package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    List<Customer> findByActive(boolean active);
    Optional<Customer> findByCpf(String cpf);
}
