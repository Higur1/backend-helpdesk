package io.github.higur.helpdesk.domain.dtos.technicianDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.enums.Profile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class TechnicianUpdateDTO implements PersonIdentity {
    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must have at most 100 characters")
    protected String name;

    @NotBlank(message = "specialty is required")
    @Size(max = 100, message = "specialty must have at most 100 characters")
    protected String specialty;

    @NotBlank(message = "phone is required")
    @Size(max = 30, message = "phone must have at most 30 characters")
    protected String phone;

    protected Set<Profile> profiles = new HashSet<>();

    public TechnicianUpdateDTO() {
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

    public Set<Integer> getProfiles() {
        return profiles.stream().map(x -> x.getCode()).collect(Collectors.toSet());
    }

    public void addProfile(Profile profile) {
        this.profiles.add(profile);
    }

    public void setProfiles(Set<Integer> profiles) {
        this.profiles = profiles == null ? new HashSet<>() : profiles.stream().map(Profile::toEnum).collect(Collectors.toSet());
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
