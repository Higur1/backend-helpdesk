package io.github.higur.helpdesk.resources;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.security.service.AuthenticatedPersonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthResourcesTest {

    @InjectMocks
    private AuthResources authResources;

    @Mock
    private AuthenticatedPersonService authenticatedPersonService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authResources).build();
    }

    @Test
    void meReturnsLoggedInPersonWithoutPasswordOrCpf() throws Exception {
        Technician technician = new Technician(2, "Higor", "11122233344", "higor@email.com", "encoded-password");
        technician.addProfile(Profile.ADMIN);
        when(authenticatedPersonService.current()).thenReturn(technician);

        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Higor"))
                .andExpect(jsonPath("$.email").value("higor@email.com"))
                .andExpect(jsonPath("$.profiles.length()").value(2))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.cpf").doesNotExist());

        verify(authenticatedPersonService).current();
    }
}
