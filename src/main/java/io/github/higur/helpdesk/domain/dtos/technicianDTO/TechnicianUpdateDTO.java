package io.github.higur.helpdesk.domain.dtos.technicianDTO;

import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.enums.Profile;

import javax.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class TechnicianUpdateDTO implements PersonIdentity {
    @NotBlank(message = "name is required")
    protected String name;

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
}