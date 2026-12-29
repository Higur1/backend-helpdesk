package io.github.higur.helpdesk.domain.dtos.customerDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import org.hibernate.validator.constraints.br.CPF;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class CustomerUpdateDTO implements PersonIdentity {

    @NotBlank(message = "name is required")
    protected String name;
    @NotBlank(message = "cpf is required")
    @CPF(message = "Invalid CPF")
    protected String cpf;
    @NotBlank(message = "email is required")
    @Email(message = "Invalid Email")
    protected String email;


    public CustomerUpdateDTO() {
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

}
