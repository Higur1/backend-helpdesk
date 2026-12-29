package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.dtos.authDTO.AuthenticatedPersonDTO;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/auth")
public class AuthResources {

    @Autowired
    private AuthenticatedPersonService authenticatedPersonService;

    @GetMapping(value = "/me")
    public ResponseEntity<AuthenticatedPersonDTO> me() {
        return ResponseEntity.ok().body(new AuthenticatedPersonDTO(authenticatedPersonService.current()));
    }
}
