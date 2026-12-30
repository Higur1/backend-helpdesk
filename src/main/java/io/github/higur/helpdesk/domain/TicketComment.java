package io.github.higur.helpdesk.domain;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class TicketComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String text;

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Person author;

    public TicketComment() {
    }

    public TicketComment(String text, Ticket ticket, Person author) {
        this.text = text;
        this.ticket = ticket;
        this.author = author;
    }

    public Integer getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public Person getAuthor() {
        return author;
    }
}
