package io.github.higur.helpdesk.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.github.higur.helpdesk.domain.enums.Profile;
import javax.persistence.Entity;
import javax.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
public class Technician extends Person {
    @JsonIgnore
    @OneToMany(mappedBy = "technician")
    private List<Ticket> tickets = new ArrayList<>();

    private String specialty;
    private String phone;

    public Technician() {
        super();
        addProfile(Profile.TECHNICIAN);
    }

    public Technician(Integer id, String name, String cpf, String email, String password) {
        super(id, name, cpf, email, password);
        addProfile(Profile.TECHNICIAN);
    }

    public Technician(String name, String cpf, String email, String password) {
        super(name, cpf, email, password);
        addProfile(Profile.TECHNICIAN);
    }

    public Technician(String name, String cpf, String email, String password, Set<Integer> profiles) {
        super(name, cpf, email, password);

        if (!profiles.contains(Profile.TECHNICIAN.getCode())) {
            addProfile(Profile.TECHNICIAN);
        }
        profiles.forEach(this::addProfile);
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

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }
}
