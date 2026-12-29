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
}
