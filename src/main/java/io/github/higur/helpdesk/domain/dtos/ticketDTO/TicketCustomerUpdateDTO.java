package io.github.higur.helpdesk.domain.dtos.ticketDTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class TicketCustomerUpdateDTO {

    @NotBlank(message = "Title is a required field")
    @Size(max = 255, message = "Title must have at most 255 characters")
    private String title;

    @Size(max = 1000, message = "Observation must have at most 1000 characters")
    private String observation;

    public TicketCustomerUpdateDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }
}
