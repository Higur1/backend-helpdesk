package io.github.higur.helpdesk.domain.dtos.ticketDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.enums.Category;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;

import java.time.LocalDate;

public class TicketRequestDTO {
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt = LocalDate.now();
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate closedAt;
    @NotNull(message = "Status is a required field")
    private Status status;
    @NotBlank(message = "Title is a required field")
    @Size(max = 255, message = "title must have at most 255 characters")
    private String title;
    @Size(max = 1000, message = "observation must have at most 1000 characters")
    private String observation;
    @NotNull(message = "Technician id is a required field")
    private Integer technicianId;
    private Integer customerId;
    @NotNull(message = "Priority is a required field")
    private Priority priority;
    @NotNull(message = "Category is a required field")
    private Category category;

    public TicketRequestDTO() {
        super();
    }

    public TicketRequestDTO(LocalDate createdAt, LocalDate closedAt, Status status, String title, String observation, Integer technicianId, Integer customerId, Priority priority) {
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.status = status;
        this.title = title;
        this.observation = observation;
        this.technicianId = technicianId;
        this.customerId = customerId;
        this.priority = priority;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDate closedAt) {
        this.closedAt = closedAt;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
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

    public Integer getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Integer technicianId) {
        this.technicianId = technicianId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
