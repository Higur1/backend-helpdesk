package io.github.higur.helpdesk.domain.dtos.customerDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.enums.Profile;

import java.time.LocalDate;
import java.util.Set;

public class CustomerResponseDTO {

    protected Integer id;
    protected String name;
    protected String cpf;
    protected String email;
    protected Boolean active;
    protected String department;
    protected String phone;
    protected String workplace;

    protected Set<Profile> profiles;

    @JsonFormat(pattern = "dd/MM/yyyy")
    protected LocalDate createdAt;

    public CustomerResponseDTO() {
        super();
    }

    public CustomerResponseDTO(Customer obj) {
        this.id = obj.getId();
        this.name = obj.getName();
        this.cpf = io.github.higur.helpdesk.domain.CpfMask.mask(obj.getCpf());
        this.email = obj.getEmail();
        this.profiles = obj.getProfiles();
        this.createdAt = obj.getCreatedAt();
        this.active = obj.getActive();
        this.department = obj.getDepartment();
        this.phone = obj.getPhone();
        this.workplace = obj.getWorkplace();
    }

    public CustomerResponseDTO(Integer id, String name, String cpf, String email, Set<Profile> profiles, LocalDate createdAt, Boolean active) {
        this.id = id;
        this.name = name;
        this.cpf = io.github.higur.helpdesk.domain.CpfMask.mask(cpf);
        this.email = email;
        this.profiles = profiles;
        this.createdAt = createdAt;
        this.active = active;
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

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = io.github.higur.helpdesk.domain.CpfMask.mask(cpf);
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

    public void addProfile(Profile profile) {
        this.profiles.add(profile);
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getActive(){
        return active;
    }

    public void setActive(Boolean active){
        this.active = active;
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
