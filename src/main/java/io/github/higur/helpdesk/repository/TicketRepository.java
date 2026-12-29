package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    List<Ticket> findByCustomerId(Integer customerId);
}
