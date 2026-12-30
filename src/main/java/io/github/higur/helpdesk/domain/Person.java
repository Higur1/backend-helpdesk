package io.github.higur.helpdesk.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.higur.helpdesk.domain.enums.Profile;
import javax.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;
    protected String name;

    @Column(unique = true)
    protected String cpf;

    @Column(unique = true)
    protected String email;
    protected String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profiles")
    protected Set<Integer> profiles = new HashSet<>();

    @JsonFormat(pattern = "dd/MM/yyyy")
    protected LocalDate createdAt = LocalDate.now();

    protected Boolean active = true;

    protected LocalDateTime updatedAt;

    @Version
    protected Long version;

    public Person() {
        super();
    }

    public Person(Integer id, String name, String cpf, String email, String password) {
        this.id = id;
        this.name = name;
        this.cpf = IdentityNormalizer.cpf(cpf);
        this.email = IdentityNormalizer.email(email);
        this.password = password;
    }

    public Person(String name, String cpf, String email, String password) {
        this.name = name;
        this.cpf = IdentityNormalizer.cpf(cpf);
        this.email = IdentityNormalizer.email(email);
        this.password = password;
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
        this.cpf = IdentityNormalizer.cpf(cpf);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = IdentityNormalizer.email(email);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<Profile> getProfiles() {
        return profiles.stream().map(Profile::toEnum).collect(Collectors.toSet());
    }

    public boolean isCustomerOnly() {
        return getProfiles().contains(Profile.CUSTOMER)
                && !getProfiles().contains(Profile.ADMIN)
                && !getProfiles().contains(Profile.TECHNICIAN);
    }

    public Set<Integer> getProfilesCode() {
        return profiles;
    }

    public void addProfile(Profile profile) {
        this.profiles.add(profile.getCode());
    }

    public void addProfile(Integer profileCode) {
        this.profiles.add(profileCode);
    }

    public void setProfiles(Set<Profile> profiles){
        this.profiles.clear();
        profiles.forEach(profile -> this.profiles.add(profile.getCode()));
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id) && Objects.equals(cpf, person.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cpf);
    }
}
