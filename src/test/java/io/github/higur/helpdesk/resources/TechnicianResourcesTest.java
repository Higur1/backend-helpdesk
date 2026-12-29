package io.github.higur.helpdesk.resources;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;

import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.resources.exceptions.ResourceExceptionHandler;
import io.github.higur.helpdesk.service.TechnicianService;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TechnicianResourcesTest {

    @InjectMocks
    private TechnicianResources technicianResources;

    @Mock
    private TechnicianService technicianService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(technicianResources)
                .setControllerAdvice(new ResourceExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void findByIdReturnsTechnician() throws Exception {
        when(technicianService.find(1)).thenReturn(createResponse(1, "Technician"));

        mockMvc.perform(get("/technicians/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Technician"))
                .andExpect(jsonPath("$.cpf").value("***.***.***-48"))
                .andExpect(jsonPath("$.email").value("technician@email.com"))
                .andExpect(jsonPath("$.profiles[0]").value("TECHNICIAN"))
                .andExpect(jsonPath("$.createdAt").value("22/12/2026"));

        verify(technicianService).find(1);
    }

    @Test
    void findByIdWithNonExistingIdReturnsNotFound() throws Exception {
        when(technicianService.find(99)).thenThrow(new ObjectNotFoundException("Object Not Found!"));

        mockMvc.perform(get("/technicians/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Object Not Found"))
                .andExpect(jsonPath("$.message").value("Object Not Found!"))
                .andExpect(jsonPath("$.path").value("/technicians/99"));

        verify(technicianService).find(99);
    }

    @Test
    void findAllReturnsTechnicians() throws Exception {
        when(technicianService.findAll(eq(true), eq(null), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                createResponse(1, "Technician"),
                createResponse(2, "Maria")
        )));

        mockMvc.perform(get("/technicians"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Technician"))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].name").value("Maria"));

        verify(technicianService).findAll(eq(true), eq(null), any(Pageable.class));
    }

    @Test
    void findAllWithActiveFalseReturnsDeactivated() throws Exception {
        when(technicianService.findAll(eq(false), eq(null), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                createResponse(3, "Deactivated")
        )));

        mockMvc.perform(get("/technicians").param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(3));

        verify(technicianService).findAll(eq(false), eq(null), any(Pageable.class));
    }

    @Test
    void saveReturnsCreatedWithLocationAndBody() throws Exception {
        when(technicianService.save(any(TechnicianRequestDTO.class))).thenReturn(createResponse(1, "Technician"));

        mockMvc.perform(post("/technicians")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/technicians/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Technician"))
                .andExpect(jsonPath("$.email").value("technician@email.com"));

        ArgumentCaptor<TechnicianRequestDTO> captor = ArgumentCaptor.forClass(TechnicianRequestDTO.class);
        verify(technicianService).save(captor.capture());
        assertEquals("Technician", captor.getValue().getName());
        assertEquals("606.884.650-48", captor.getValue().getCpf());
        assertEquals("technician@email.com", captor.getValue().getEmail());
        assertEquals("raw-password", captor.getValue().getPassword());
    }

    @Test
    void saveWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/technicians")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Conflict fields"))
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.errors.length()").value(7));

        verify(technicianService, never()).save(any());
    }

    @Test
    void updateReturnsUpdatedTechnician() throws Exception {
        when(technicianService.update(eq(1), any(TechnicianUpdateDTO.class)))
                .thenReturn(createResponse(1, "Updated Technician"));

        mockMvc.perform(put("/technicians/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Technician"));

        ArgumentCaptor<TechnicianUpdateDTO> captor = ArgumentCaptor.forClass(TechnicianUpdateDTO.class);
        verify(technicianService).update(eq(1), captor.capture());
        assertEquals("Technician", captor.getValue().getName());
        assertEquals(null, captor.getValue().getCpf());
        assertEquals(null, captor.getValue().getEmail());
    }

    @Test
    void updateWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(put("/technicians/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidUpdateJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(3));

        verify(technicianService, never()).update(any(), any());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/technicians/{id}", 1))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(technicianService).delete(1);
    }

    @Test
    void deleteWithDataIntegrityViolationReturnsBadRequest() throws Exception {
        doThrow(new DataIntegrityViolationException("Is not possible delete technician with tickets OPEN or PROCEEDING"))
                .when(technicianService).delete(1);

        mockMvc.perform(delete("/technicians/{id}", 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Data Violation"))
                .andExpect(jsonPath("$.message").value("Is not possible delete technician with tickets OPEN or PROCEEDING"))
                .andExpect(jsonPath("$.path").value("/technicians/1"));

        verify(technicianService).delete(1);
    }

    private TechnicianResponseDTO createResponse(Integer id, String name) {
        return new TechnicianResponseDTO(
                id,
                name,
                "606.884.650-48",
                "technician@email.com",
                Set.of(Profile.TECHNICIAN),
                LocalDate.of(2026, 12, 22),
                true
        );
    }

    private String validRequestJson() {
        return "{"
                + "\"name\":\"Technician\","
                + "\"cpf\":\"606.884.650-48\","
                + "\"email\":\"technician@email.com\","
                + "\"password\":\"raw-password\","
                + "\"specialty\":\"Networks\","
                + "\"phone\":\"11999998888\""
                + "}";
    }

    private String invalidRequestJson() {
        return "{"
                + "\"name\":\"\","
                + "\"cpf\":\"123\","
                + "\"email\":\"invalid-email\","
                + "\"password\":\"\""
                + "}";
    }

    private String validUpdateJson() {
        return "{"
                + "\"name\":\"Technician\","
                + "\"specialty\":\"Networks\","
                + "\"phone\":\"11999998888\""
                + "}";
    }

    private String invalidUpdateJson() {
        return "{"
                + "\"name\":\"\","
                + "\"cpf\":\"123\","
                + "\"email\":\"invalid-email\""
                + "}";
    }

    @Test
    void reactivateReturnsNoContent() throws Exception {
        mockMvc.perform(patch("/technicians/{id}/reactivate", 1))
                .andExpect(status().isNoContent());

        verify(technicianService).reactivate(1);
    }
}
