package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.Ticket;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TechnicianMapperTest {

    private final TechnicianMapper mapper = new TechnicianMapper();

    @Test
    void toDtoCopiesAllResponseFields() {
        Technician technician = createTechnician();
        technician.addProfile(Profile.ADMIN);

        TechnicianResponseDTO result = mapper.toDTO(technician);

        assertEquals(2, result.getId());
        assertEquals("Technician", result.getName());
        assertEquals("***.***.***-66", result.getCpf());
        assertEquals("technician@email.com", result.getEmail());
        assertEquals(Set.of(Profile.TECHNICIAN, Profile.ADMIN), result.getProfiles());
        assertEquals(LocalDate.of(2026, 12, 22), result.getCreatedAt());
        assertTrue(result.getActive());
    }

    @Test
    void toEntityCopiesRequestFieldsAndKeepsTechnicianProfile() {
        TechnicianRequestDTO request = createRequest();
        request.addProfile(Profile.ADMIN);

        Technician result = mapper.toEntity(request);

        assertNull(result.getId());
        assertEquals("Updated Technician", result.getName());
        assertEquals("11122233344", result.getCpf());
        assertEquals("updated@email.com", result.getEmail());
        assertEquals("new-password", result.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN, Profile.ADMIN), result.getProfiles());
    }

    @Test
    void toEntityWithoutRequestProfilesAddsTechnicianProfile() {
        TechnicianRequestDTO request = createRequest();

        Technician result = mapper.toEntity(request);

        assertEquals(Set.of(Profile.TECHNICIAN), result.getProfiles());
    }

    @Test
    void updateFromDtoChangesOnlyName() {
        Technician technician = createTechnician();
        technician.addProfile(Profile.ADMIN);
        List<Ticket> tickets = List.of(new Ticket());
        technician.setTickets(tickets);
        TechnicianUpdateDTO update = createUpdate();
        update.addProfile(Profile.CUSTOMER);

        mapper.updateFromDTO(technician, update);

        assertEquals("Updated Technician", technician.getName());
        assertEquals("Networks", technician.getSpecialty());
        assertEquals("11999998888", technician.getPhone());
        assertEquals("99988877766", technician.getCpf());
        assertEquals("technician@email.com", technician.getEmail());
        assertEquals(2, technician.getId());
        assertEquals("encoded-password", technician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN, Profile.ADMIN), technician.getProfiles());
        assertEquals(LocalDate.of(2026, 12, 22), technician.getCreatedAt());
        assertSame(tickets, technician.getTickets());
    }

    private Technician createTechnician() {
        Technician technician = new Technician(
                2,
                "Technician",
                "99988877766",
                "technician@email.com",
                "encoded-password"
        );
        technician.setCreatedAt(LocalDate.of(2026, 12, 22));
        return technician;
    }

    private TechnicianRequestDTO createRequest() {
        TechnicianRequestDTO request = new TechnicianRequestDTO();
        request.setName("Updated Technician");
        request.setCpf("11122233344");
        request.setEmail("updated@email.com");
        request.setPassword("new-password");
        request.setCreatedAt(LocalDate.of(2026, 12, 23));
        return request;
    }

    private TechnicianUpdateDTO createUpdate() {
        TechnicianUpdateDTO update = new TechnicianUpdateDTO();
        update.setName("Updated Technician");
        update.setSpecialty("Networks");
        update.setPhone("11999998888");
        return update;
    }
}
