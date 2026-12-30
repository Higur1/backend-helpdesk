package io.github.higur.helpdesk.repository;

import io.github.higur.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    Page<Ticket> findByCustomerIdAndTitleContainingIgnoreCase(Integer customerId, String title, Pageable pageable);
    Page<Ticket> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Ticket> findByCustomerIdAndStatusAndTitleContainingIgnoreCase(Integer customerId, Integer status, String title, Pageable pageable);
    Page<Ticket> findByStatusAndTitleContainingIgnoreCase(Integer status, String title, Pageable pageable);
}
