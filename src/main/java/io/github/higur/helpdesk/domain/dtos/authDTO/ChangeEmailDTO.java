package io.github.higur.helpdesk.domain.dtos.authDTO;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class ChangeEmailDTO {

    @NotBlank(message = "email is required")
    @Email(message = "Invalid Email")
    private String newEmail;

    public ChangeEmailDTO() {
    }

    public String getNewEmail() {
        return newEmail;
    }

    public void setNewEmail(String newEmail) {
        this.newEmail = newEmail;
    }
}
