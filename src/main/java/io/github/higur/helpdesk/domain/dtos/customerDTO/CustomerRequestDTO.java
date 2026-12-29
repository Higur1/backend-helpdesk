package io.github.higur.helpdesk.domain.dtos.customerDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public class CustomerRequestDTO implements PersonIdentity {
    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must have at most 100 characters")
    protected String name;

    @NotBlank(message = "department is required")
    @Size(max = 100, message = "department must have at most 100 characters")
    protected String department;

    @NotBlank(message = "phone is required")
    @Size(max = 30, message = "phone must have at most 30 characters")
    protected String phone;

    @NotBlank(message = "workplace is required")
    @Size(max = 100, message = "workplace must have at most 100 characters")
    protected String workplace;
    @NotBlank(message = "cpf is required")
    @CPF(message = "Invalid CPF")
    protected String cpf;
    @NotBlank(message = "email is required")
    @Email(message = "Invalid Email")
    protected String email;
    @NotBlank(message = "password is required")
    @Size(min = 8, max = 72, message = "password must have between 8 and 72 characters")
    protected String password;


    @JsonFormat(pattern = "dd/MM/yyyy")
    protected LocalDate createdAt;

    public CustomerRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    @Override
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWorkplace() {
        return workplace;
    }

    public void setWorkplace(String workplace) {
        this.workplace = workplace;
    }
}
