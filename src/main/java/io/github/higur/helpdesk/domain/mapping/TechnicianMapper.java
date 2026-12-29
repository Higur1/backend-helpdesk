package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
import org.springframework.stereotype.Component;

@Component
public class TechnicianMapper {
    public TechnicianResponseDTO toDTO(Technician technician) {
        TechnicianResponseDTO dto = new TechnicianResponseDTO(
                technician.getId(),
                technician.getName(),
                technician.getCpf(),
                technician.getEmail(),
                technician.getProfiles(),
                technician.getCreatedAt(),
                technician.getActive()
        );
        dto.setSpecialty(technician.getSpecialty());
        dto.setPhone(technician.getPhone());
        return dto;
    }

    public Technician toEntity(TechnicianRequestDTO technicianRequestDTO) {
        Technician technician = new Technician(
                technicianRequestDTO.getName(),
                technicianRequestDTO.getCpf(),
                technicianRequestDTO.getEmail(),
                technicianRequestDTO.getPassword(),
                technicianRequestDTO.getProfiles()
        );
        technician.setSpecialty(technicianRequestDTO.getSpecialty());
        technician.setPhone(technicianRequestDTO.getPhone());
        return technician;
    }

    public void updateFromDTO(Technician oldTechnician, TechnicianUpdateDTO technicianUpdateDTO) {
        oldTechnician.setName(technicianUpdateDTO.getName());
        oldTechnician.setSpecialty(technicianUpdateDTO.getSpecialty());
        oldTechnician.setPhone(technicianUpdateDTO.getPhone());
    }
}
