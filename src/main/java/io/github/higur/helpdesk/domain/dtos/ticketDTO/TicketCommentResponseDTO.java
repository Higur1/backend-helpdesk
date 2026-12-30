package io.github.higur.helpdesk.domain.dtos.ticketDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.TicketComment;

import java.time.LocalDateTime;

public class TicketCommentResponseDTO {

    private Integer id;
    private String text;
    private Integer authorId;
    private String authorName;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime createdAt;

    public TicketCommentResponseDTO(TicketComment comment) {
        this.id = comment.getId();
        this.text = comment.getText();
        this.authorId = comment.getAuthor().getId();
        this.authorName = comment.getAuthor().getName();
        this.createdAt = comment.getCreatedAt();
    }

    public Integer getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Integer getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
