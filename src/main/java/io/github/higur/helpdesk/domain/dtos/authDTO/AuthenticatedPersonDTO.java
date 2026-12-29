package io.github.higur.helpdesk.domain.dtos.authDTO;

import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.enums.Profile;

import java.util.Set;

public class AuthenticatedPersonDTO {

    private Integer id;
    private String name;
    private String email;
    private Set<Profile> profiles;

    public AuthenticatedPersonDTO() {
    }

    public AuthenticatedPersonDTO(Person person) {
        this.id = person.getId();
        this.name = person.getName();
        this.email = person.getEmail();
        this.profiles = person.getProfiles();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Profile> getProfiles() {
        return profiles;
    }

    public void setProfiles(Set<Profile> profiles) {
        this.profiles = profiles;
    }
}
