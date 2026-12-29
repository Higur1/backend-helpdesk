package io.github.higur.helpdesk.domain.dtos.authDTO;

import org.hibernate.validator.constraints.br.CPF;

import javax.validation.constraints.NotBlank;

public class CorrectCpfDTO {

    @NotBlank(message = "cpf is required")
    @CPF(message = "Invalid CPF")
    private String cpf;

    public CorrectCpfDTO() {
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
