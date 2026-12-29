package io.github.higur.helpdesk.resources;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;

import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.resources.exceptions.ResourceExceptionHandler;
import io.github.higur.helpdesk.service.CustomerService;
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
public class CustomerResourcesTest {

    @InjectMocks
    private CustomerResources customerResources;

    @Mock
    private CustomerService customerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerResources)
                .setControllerAdvice(new ResourceExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void findByIdReturnsCustomer() throws Exception {
        when(customerService.find(1)).thenReturn(createResponse(1, "Customer"));

        mockMvc.perform(get("/customers/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Customer"))
                .andExpect(jsonPath("$.cpf").value("***.***.***-48"))
                .andExpect(jsonPath("$.email").value("customer@email.com"))
                .andExpect(jsonPath("$.profiles[0]").value("CUSTOMER"))
                .andExpect(jsonPath("$.createdAt").value("22/12/2026"));

        verify(customerService).find(1);
    }

    @Test
    void findByIdWithNonExistingIdReturnsNotFound() throws Exception {
        when(customerService.find(99)).thenThrow(new ObjectNotFoundException("Object Not Found!"));

        mockMvc.perform(get("/customers/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Object Not Found"))
                .andExpect(jsonPath("$.message").value("Object Not Found!"))
                .andExpect(jsonPath("$.path").value("/customers/99"));

        verify(customerService).find(99);
    }

    @Test
    void findAllReturnsCustomers() throws Exception {
        when(customerService.findAll(eq(true), eq(null), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                createResponse(1, "Customer"),
                createResponse(2, "Maria")
        )));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Customer"))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].name").value("Maria"));

        verify(customerService).findAll(eq(true), eq(null), any(Pageable.class));
    }

    @Test
    void findAllWithActiveFalseReturnsDeactivated() throws Exception {
        when(customerService.findAll(eq(false), eq(null), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                createResponse(3, "Deactivated")
        )));

        mockMvc.perform(get("/customers").param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(3));

        verify(customerService).findAll(eq(false), eq(null), any(Pageable.class));
    }

    @Test
    void saveReturnsCreatedWithLocationAndBody() throws Exception {
        when(customerService.save(any(CustomerRequestDTO.class))).thenReturn(createResponse(1, "Customer"));

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/customers/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Customer"))
                .andExpect(jsonPath("$.email").value("customer@email.com"));

        ArgumentCaptor<CustomerRequestDTO> captor = ArgumentCaptor.forClass(CustomerRequestDTO.class);
        verify(customerService).save(captor.capture());
        assertEquals("Customer", captor.getValue().getName());
        assertEquals("606.884.650-48", captor.getValue().getCpf());
        assertEquals("customer@email.com", captor.getValue().getEmail());
        assertEquals("raw-password", captor.getValue().getPassword());
    }

    @Test
    void saveWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Conflict fields"))
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.errors.length()").value(8));

        verify(customerService, never()).save(any());
    }

    @Test
    void updateReturnsUpdatedCustomer() throws Exception {
        when(customerService.update(eq(1), any(CustomerUpdateDTO.class)))
                .thenReturn(createResponse(1, "Updated Customer"));

        mockMvc.perform(put("/customers/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Customer"));

        ArgumentCaptor<CustomerUpdateDTO> captor = ArgumentCaptor.forClass(CustomerUpdateDTO.class);
        verify(customerService).update(eq(1), captor.capture());
        assertEquals("Customer", captor.getValue().getName());
        assertEquals(null, captor.getValue().getCpf());
        assertEquals(null, captor.getValue().getEmail());
    }

    @Test
    void updateWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(put("/customers/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidUpdateJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(4));

        verify(customerService, never()).update(any(), any());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/customers/{id}", 1))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(customerService).delete(1);
    }

    @Test
    void deleteWithDataIntegrityViolationReturnsBadRequest() throws Exception {
        doThrow(new DataIntegrityViolationException("Is not possible delete customer with tickets OPEN or PROCEEDING"))
                .when(customerService).delete(1);

        mockMvc.perform(delete("/customers/{id}", 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Data Violation"))
                .andExpect(jsonPath("$.message").value("Is not possible delete customer with tickets OPEN or PROCEEDING"))
                .andExpect(jsonPath("$.path").value("/customers/1"));

        verify(customerService).delete(1);
    }

    private CustomerResponseDTO createResponse(Integer id, String name) {
        return new CustomerResponseDTO(
                id,
                name,
                "606.884.650-48",
                "customer@email.com",
                Set.of(Profile.CUSTOMER),
                LocalDate.of(2026, 12, 22),
                true
        );
    }

    private String validRequestJson() {
        return "{"
                + "\"name\":\"Customer\","
                + "\"cpf\":\"606.884.650-48\","
                + "\"email\":\"customer@email.com\","
                + "\"password\":\"raw-password\","
                + "\"department\":\"Finance\","
                + "\"phone\":\"11999998888\","
                + "\"workplace\":\"Building A\""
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
                + "\"name\":\"Customer\","
                + "\"cpf\":\"606.884.650-48\","
                + "\"email\":\"customer@email.com\","
                + "\"department\":\"Finance\","
                + "\"phone\":\"11999998888\","
                + "\"workplace\":\"Building A\""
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
        mockMvc.perform(patch("/customers/{id}/reactivate", 1))
                .andExpect(status().isNoContent());

        verify(customerService).reactivate(1);
    }
}
