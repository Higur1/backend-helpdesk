package io.github.higur.helpdesk.domain.dtos.ticketDTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class TicketCommentRequestDTO {

    @NotBlank(message = "Text is a required field")
    @Size(max = 1000, message = "Text must have at most 1000 characters")
    private String text;

    public TicketCommentRequestDTO() {
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
