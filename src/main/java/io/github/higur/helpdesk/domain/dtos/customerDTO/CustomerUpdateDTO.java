package io.github.higur.helpdesk.domain.dtos.customerDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CustomerUpdateDTO implements PersonIdentity {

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
