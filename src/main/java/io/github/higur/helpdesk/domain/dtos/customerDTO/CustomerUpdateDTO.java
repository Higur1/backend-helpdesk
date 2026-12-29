package io.github.higur.helpdesk.domain.dtos.customerDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;

import javax.validation.constraints.NotBlank;

public class CustomerUpdateDTO implements PersonIdentity {

    @NotBlank(message = "name is required")
    protected String name;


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
        return null;
    }

    @Override
    public String getEmail() {
        return null;
    }

}
