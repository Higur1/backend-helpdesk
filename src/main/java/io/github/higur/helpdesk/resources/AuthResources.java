package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.dtos.authDTO.AcceptInviteDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.ChangeEmailDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.ConfirmEmailChangeDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.AuthenticatedPersonDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.ForgotPasswordDTO;
import io.github.higur.helpdesk.domain.dtos.authDTO.ResetPasswordDTO;
import io.github.higur.helpdesk.service.CustomerInviteService;
import io.github.higur.helpdesk.service.EmailChangeService;
import io.github.higur.helpdesk.service.PasswordResetService;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping(value = "/auth")
public class AuthResources {

    private final AuthenticatedPersonService authenticatedPersonService;

    private final PasswordResetService passwordResetService;

    private final CustomerInviteService customerInviteService;

    private final EmailChangeService emailChangeService;

    public AuthResources(AuthenticatedPersonService authenticatedPersonService, PasswordResetService passwordResetService, CustomerInviteService customerInviteService, EmailChangeService emailChangeService) {
        this.authenticatedPersonService = authenticatedPersonService;
        this.passwordResetService = passwordResetService;
        this.customerInviteService = customerInviteService;
        this.emailChangeService = emailChangeService;
    }

    @PostMapping(value = "/change-email")
    public ResponseEntity<Void> changeEmail(@Valid @RequestBody ChangeEmailDTO dto) {
        emailChangeService.requestChange(dto.getNewEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/confirm-email-change")
    public ResponseEntity<Void> confirmEmailChange(@Valid @RequestBody ConfirmEmailChangeDTO dto) {
        emailChangeService.confirmChange(dto.getToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/accept-invite")
    public ResponseEntity<Void> acceptInvite(@Valid @RequestBody AcceptInviteDTO dto) {
        customerInviteService.accept(dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordDTO dto) {
        passwordResetService.requestReset(dto.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        passwordResetService.resetPassword(dto.getToken(), dto.getPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/me")
    public ResponseEntity<AuthenticatedPersonDTO> me() {
        return ResponseEntity.ok().body(new AuthenticatedPersonDTO(authenticatedPersonService.current()));
    }
}
