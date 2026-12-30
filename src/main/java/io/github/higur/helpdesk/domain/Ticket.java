package io.github.higur.helpdesk.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.enums.Category;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate closedAt;

    private Integer priorityId;
    private Integer categoryId;
    private Integer statusId;
    private LocalDateTime updatedAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dueAt;

    @Version
    private Long version;

    private String title;
    private String observation;
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @ManyToOne
    @JoinColumn(name = "technician_id")
    private Technician technician;

    public Ticket() {
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDate getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDate dueAt) {
        this.dueAt = dueAt;
    }

    public boolean isOverdue() {
        return dueAt != null && closedAt == null && LocalDate.now().isAfter(dueAt);
    }

    public Long getVersion() {
        return version;
    }

    public Ticket(Integer id, LocalDate createdAt, LocalDate closedAt, Status status, String title, String observation, Technician technician, Customer customer, Priority priority) {
        this.id = id;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.statusId = status.getCode();
        this.title = title;
        this.observation = observation;
        this.technician = technician;
        this.customer = customer;
        this.priorityId = priority.getCode();
    }

    public Ticket(LocalDate createdAt, LocalDate closedAt, Integer statusId, String title, String observation, Technician technician, Customer customer, Integer priorityId) {
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.statusId = statusId;
        this.title = title;
        this.observation = observation;
        this.technician = technician;
        this.customer = customer;
        this.priorityId = priorityId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getPriority() {
        return priorityId;
    }

    public void setPriority(Integer priority) {
        this.priorityId = priority;
    }

    public Category getCategory() {
        return Category.toEnum(categoryId);
    }

    public void setCategory(Category category) {
        this.categoryId = category == null ? null : category.getCode();
    }

    public Integer getStatus() {
        return statusId;
    }

    public void setStatus(Integer statusId) {
        this.statusId = statusId;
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

    public Technician getTechnician() {
        return technician;
    }

    public void setTechnician(Technician technician) {
        this.technician = technician;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(id, ticket.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
