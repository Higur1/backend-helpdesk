package io.github.higur.helpdesk.resources;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;

import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketRequestDTO;
import io.github.higur.helpdesk.domain.dtos.ticketDTO.TicketResponseDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.resources.exceptions.ResourceExceptionHandler;
import io.github.higur.helpdesk.service.TicketService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TicketResourcesTest {

    @InjectMocks
    private TicketResources ticketResources;

    @Mock
    private TicketService ticketService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ticketResources)
                .setControllerAdvice(new ResourceExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void findReturnsTicket() throws Exception {
        when(ticketService.findById(1)).thenReturn(createResponse(1, "Ticket title", Status.OPEN));

        mockMvc.perform(get("/tickets/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Ticket title"))
                .andExpect(jsonPath("$.observation").value("Ticket observation"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.technicianId").value(2))
                .andExpect(jsonPath("$.technicianName").value("Technician"))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Customer"))
                .andExpect(jsonPath("$.createdAt").value("22/12/2026"));

        verify(ticketService).findById(1);
    }

    @Test
    void findWithNonExistingIdReturnsNotFound() throws Exception {
        when(ticketService.findById(99)).thenThrow(new ObjectNotFoundException("Ticket Not Found!"));

        mockMvc.perform(get("/tickets/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Object Not Found"))
                .andExpect(jsonPath("$.message").value("Ticket Not Found!"))
                .andExpect(jsonPath("$.path").value("/tickets/99"));

        verify(ticketService).findById(99);
    }

    @Test
    void findAllReturnsTickets() throws Exception {
        when(ticketService.findAll(eq(null), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                createResponse(1, "First ticket", Status.OPEN),
                createResponse(2, "Second ticket", Status.PROCEEDING)
        )));

        mockMvc.perform(get("/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("First ticket"))
                .andExpect(jsonPath("$.content[0].status").value("OPEN"))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].title").value("Second ticket"))
                .andExpect(jsonPath("$.content[1].status").value("PROCEEDING"));

        verify(ticketService).findAll(eq(null), any(Pageable.class));
    }

    @Test
    void saveReturnsCreatedWithLocationAndBody() throws Exception {
        when(ticketService.save(any(TicketRequestDTO.class)))
                .thenReturn(createResponse(1, "Ticket title", Status.OPEN));

        mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/tickets/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Ticket title"))
                .andExpect(jsonPath("$.status").value("OPEN"));

        ArgumentCaptor<TicketRequestDTO> captor = ArgumentCaptor.forClass(TicketRequestDTO.class);
        verify(ticketService).save(captor.capture());
        assertEquals(Status.OPEN, captor.getValue().getStatus());
        assertEquals("Ticket title", captor.getValue().getTitle());
        assertEquals("Ticket observation", captor.getValue().getObservation());
        assertEquals(2, captor.getValue().getTechnicianId());
        assertEquals(1, captor.getValue().getCustomerId());
        assertEquals(Priority.MEDIUM, captor.getValue().getPriority());
    }

    @Test
    void saveWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Conflict fields"))
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.errors.length()").value(5));

        verify(ticketService, never()).save(any());
    }

    @Test
    void saveWithNonExistingCustomerReturnsNotFound() throws Exception {
        when(ticketService.save(any(TicketRequestDTO.class)))
                .thenThrow(new ObjectNotFoundException("Customer Not Found"));

        mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer Not Found"))
                .andExpect(jsonPath("$.path").value("/tickets"));

        verify(ticketService).save(any(TicketRequestDTO.class));
    }

    @Test
    void updateReturnsUpdatedTicket() throws Exception {
        when(ticketService.update(eq(1), any(TicketRequestDTO.class)))
                .thenReturn(createResponse(1, "Updated ticket", Status.CLOSED));

        mockMvc.perform(put("/tickets/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated ticket"))
                .andExpect(jsonPath("$.status").value("CLOSED"));

        ArgumentCaptor<TicketRequestDTO> captor = ArgumentCaptor.forClass(TicketRequestDTO.class);
        verify(ticketService).update(eq(1), captor.capture());
        assertEquals(Status.OPEN, captor.getValue().getStatus());
        assertEquals("Ticket title", captor.getValue().getTitle());
        assertEquals(2, captor.getValue().getTechnicianId());
        assertEquals(1, captor.getValue().getCustomerId());
    }

    @Test
    void updateWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(put("/tickets/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(5));

        verify(ticketService, never()).update(any(), any());
    }

    @Test
    void updateWithNonExistingTicketReturnsNotFound() throws Exception {
        when(ticketService.update(eq(99), any(TicketRequestDTO.class)))
                .thenThrow(new ObjectNotFoundException("Ticket Not Found"));

        mockMvc.perform(put("/tickets/{id}", 99)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Ticket Not Found"))
                .andExpect(jsonPath("$.path").value("/tickets/99"));

        verify(ticketService).update(eq(99), any(TicketRequestDTO.class));
    }

    private TicketResponseDTO createResponse(Integer id, String title, Status status) {
        return new TicketResponseDTO(
                id,
                LocalDate.of(2026, 12, 22),
                null,
                status,
                title,
                "Ticket observation",
                2,
                "Technician",
                1,
                "Customer",
                Priority.MEDIUM
        );
    }

    private String validRequestJson() {
        return "{"
                + "\"status\":\"OPEN\","
                + "\"title\":\"Ticket title\","
                + "\"observation\":\"Ticket observation\","
                + "\"technicianId\":2,"
                + "\"customerId\":1,"
                + "\"priority\":\"MEDIUM\","
                + "\"category\":\"SOFTWARE\""
                + "}";
    }

    private String invalidRequestJson() {
        return "{"
                + "\"title\":\"\","
                + "\"observation\":\"Ticket observation\""
                + "}";
    }
}
