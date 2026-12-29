package io.github.higur.helpdesk.domain.dtos.authDTO;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class InviteCustomerDTO {

    @NotBlank(message = "email is required")
    @Email(message = "Invalid Email")
    private String email;

    public InviteCustomerDTO() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
