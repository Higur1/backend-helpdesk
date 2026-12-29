package io.github.higur.helpdesk.domain.dtos.customerDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.enums.Profile;
import org.hibernate.validator.constraints.br.CPF;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomerUpdateDTO implements PersonIdentity {

    @NotBlank(message = "name is required")
    protected String name;
    @NotBlank(message = "cpf is required")
    @CPF(message = "Invalid CPF")
    protected String cpf;
    @NotBlank(message = "email is required")
    @Email(message = "Invalid Email")
    protected String email;

    protected Set<Profile> profiles = new HashSet<>();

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

    public Set<Integer> getProfiles() {
        return profiles.stream().map(profile -> profile.getCode()).collect(Collectors.toSet());
    }

    public void addProfile(Profile profile) {
        this.profiles.add(profile);
    }
}
