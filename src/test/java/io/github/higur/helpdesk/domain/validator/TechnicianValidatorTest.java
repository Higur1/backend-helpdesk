package io.github.higur.helpdesk.domain.validator;

import io.github.higur.helpdesk.domain.Person;
import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.enums.Priority;
import io.github.higur.helpdesk.domain.enums.Status;
import io.github.higur.helpdesk.repository.PersonRepository;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TechnicianValidatorTest {

    @InjectMocks
    private TechnicianValidator technicianValidator;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private TechnicianRepository technicianRepository;

    @Test
    void cpfExistsWhenCpfIsNotFoundReturnsFalse() {
        TechnicianRequestDTO data = createRequestDTO();
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.empty());

        boolean result = technicianValidator.cpfExists(data, 1);

        assertFalse(result);
        verify(personRepository).findByCpf(data.getCpf());
    }

    @Test
    void cpfExistsWhenCpfBelongsToAnotherPersonReturnsTrue() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(2);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.cpfExists(data, 1);

        assertTrue(result);
    }

    @Test
    void cpfExistsWhenCpfBelongsToSameTechnicianReturnsFalse() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(1);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.cpfExists(data, 1);

        assertFalse(result);
    }

    @Test
    void cpfExistsWhenNewTechnicianCpfIsFoundReturnsTrue() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(2);
        when(personRepository.findByCpf(data.getCpf())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.cpfExists(data, null);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailIsNotFoundReturnsFalse() {
        TechnicianRequestDTO data = createRequestDTO();
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.empty());

        boolean result = technicianValidator.emailExists(data, 1);

        assertFalse(result);
        verify(personRepository).findByEmail(data.getEmail());
    }

    @Test
    void emailExistsWhenEmailBelongsToAnotherPersonReturnsTrue() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(2);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.emailExists(data, 1);

        assertTrue(result);
    }

    @Test
    void emailExistsWhenEmailBelongsToSameTechnicianReturnsFalse() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(1);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.emailExists(data, 1);

        assertFalse(result);
    }

    @Test
    void emailExistsWhenNewTechnicianEmailIsFoundReturnsTrue() {
        TechnicianRequestDTO data = createRequestDTO();
        Person found = createTechnician(2);
        when(personRepository.findByEmail(data.getEmail())).thenReturn(Optional.of(found));

        boolean result = technicianValidator.emailExists(data, null);

        assertTrue(result);
    }

    @Test
    void haveATicketOpenOrProceedingWithOpenTicketReturnsTrue() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.OPEN)), true);
    }

    @Test
    void haveATicketOpenOrProceedingWithProceedingTicketReturnsTrue() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.PROCEEDING)), true);
    }

    @Test
    void haveATicketOpenOrProceedingWithClosedAndProceedingTicketsReturnsTrue() {
        assertHaveATicketOpenOrProceeding(
                List.of(createTicket(Status.CLOSED), createTicket(Status.PROCEEDING)),
                true
        );
    }

    @Test
    void haveATicketOpenOrProceedingWithOnlyClosedTicketsReturnsFalse() {
        assertHaveATicketOpenOrProceeding(List.of(createTicket(Status.CLOSED)), false);
    }

    @Test
    void haveATicketOpenOrProceedingWithoutTicketsReturnsFalse() {
        assertHaveATicketOpenOrProceeding(Collections.emptyList(), false);
    }

    @Test
    void haveATicketOpenOrProceedingWhenTechnicianIsNotFoundReturnsFalse() {
        Technician technician = createTechnician(99);
        when(technicianRepository.findById(99)).thenReturn(Optional.empty());

        boolean result = technicianValidator.haveATicketOpenOrProceeding(technician);

        assertFalse(result);
        verify(technicianRepository).findById(99);
    }

    private void assertHaveATicketOpenOrProceeding(List<Ticket> tickets, boolean expected) {
        Technician technician = createTechnician(1);
        Technician found = createTechnician(1);
        found.setTickets(tickets);
        when(technicianRepository.findById(1)).thenReturn(Optional.of(found));

        boolean result = technicianValidator.haveATicketOpenOrProceeding(technician);

        if (expected) {
            assertTrue(result);
        } else {
            assertFalse(result);
        }
        verify(technicianRepository).findById(1);
    }

    private TechnicianRequestDTO createRequestDTO() {
        TechnicianRequestDTO data = new TechnicianRequestDTO();
        data.setName("Technician");
        data.setCpf("99988877766");
        data.setEmail("technician@email.com");
        return data;
    }

    private Technician createTechnician(Integer id) {
        return new Technician(id, "Technician", "99988877766", "technician@email.com", "encoded-password");
    }

    private Ticket createTicket(Status status) {
        Ticket ticket = new Ticket();
        ticket.setId(1);
        ticket.setCreatedAt(LocalDate.of(2026, 12, 22));
        ticket.setStatus(status.getCode());
        ticket.setTitle("Ticket title");
        ticket.setObservation("Ticket observation");
        ticket.setPriority(Priority.MEDIUM.getCode());
        return ticket;
    }
}