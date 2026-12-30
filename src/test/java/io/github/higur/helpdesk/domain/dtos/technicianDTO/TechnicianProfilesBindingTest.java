package io.github.higur.helpdesk.domain.dtos.technicianDTO;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechnicianProfilesBindingTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void requestProfilesBindFromCodes() throws Exception {
        TechnicianRequestDTO dto = mapper.readValue("{\"profiles\":[0,2]}", TechnicianRequestDTO.class);

        assertEquals(2, dto.getProfiles().size());
        assertTrue(dto.getProfiles().contains(0));
        assertTrue(dto.getProfiles().contains(2));
    }

    @Test
    void updateProfilesBindFromCodes() throws Exception {
        TechnicianUpdateDTO dto = mapper.readValue("{\"profiles\":[2]}", TechnicianUpdateDTO.class);

        assertEquals(1, dto.getProfiles().size());
        assertTrue(dto.getProfiles().contains(2));
    }
}
