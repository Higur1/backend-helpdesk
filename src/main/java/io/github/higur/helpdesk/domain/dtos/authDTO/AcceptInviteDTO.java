package io.github.higur.helpdesk.domain.dtos.authDTO;

import org.hibernate.validator.constraints.br.CPF;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class AcceptInviteDTO {

    @NotBlank(message = "token is required")
    private String token;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "cpf is required")
    @CPF(message = "Invalid CPF")
    private String cpf;

    @NotBlank(message = "department is required")
    @Size(max = 100, message = "department must have at most 100 characters")
    private String department;

    @NotBlank(message = "phone is required")
    @Size(max = 30, message = "phone must have at most 30 characters")
    private String phone;

    @NotBlank(message = "workplace is required")
    @Size(max = 100, message = "workplace must have at most 100 characters")
    private String workplace;

    @NotBlank(message = "password is required")
    @Size(min = 8, max = 72, message = "password must have between 8 and 72 characters")
    private String password;

    public AcceptInviteDTO() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
