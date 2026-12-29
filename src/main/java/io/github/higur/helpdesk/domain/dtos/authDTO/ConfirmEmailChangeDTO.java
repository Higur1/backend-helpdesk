package io.github.higur.helpdesk.domain.dtos.authDTO;

import javax.validation.constraints.NotBlank;

public class ConfirmEmailChangeDTO {

    @NotBlank(message = "token is required")
    private String token;

    public ConfirmEmailChangeDTO() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
