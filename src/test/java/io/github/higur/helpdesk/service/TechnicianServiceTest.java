package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.mapping.TechnicianMapper;
import io.github.higur.helpdesk.domain.validator.TechnicianValidator;
import io.github.higur.helpdesk.repository.TechnicianRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TechnicianServiceTest {

    @InjectMocks
    private TechnicianService technicianService;

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private TechnicianMapper mapper;

    @Mock
    private TechnicianValidator validator;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    void findWithExistingIdReturnsDto() {
        Technician technician = createTechnician(1);
        when(technicianRepository.findById(1)).thenReturn(Optional.of(technician));

        TechnicianResponseDTO result = technicianService.find(1);

        assertEquals(1, result.getId());
        assertEquals("Higor", result.getName());
        assertEquals("higor@email.com", result.getEmail());
        verify(technicianRepository).findById(1);
    }

    @Test
    void findWithNonExistingIdThrowsObjectNotFoundException() {
        when(technicianRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> technicianService.find(99)
        );

        assertEquals("Object Not Found!", exception.getMessage());
        verify(technicianRepository).findById(99);
    }

    @Test
    void saveWithoutConflictsEncodesPasswordSavesAndReturnsDto() {
        TechnicianRequestDTO request = createRequest();
        Technician technician = createTechnician(1);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(technician);

        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(request)).thenReturn(technician);
        when(validator.cpfExists(technician)).thenReturn(false);
        when(validator.emailExists(technician)).thenReturn(false);
        when(technicianRepository.save(technician)).thenReturn(technician);
        when(mapper.toDTO(technician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.save(request);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", request.getPassword());
        verify(passwordEncoder).encode("raw-password");
        verify(technicianRepository).save(technician);
    }

    @Test
    void saveWithDuplicatedCpfThrowsDataIntegrityViolationException() {
        assertSaveConflict(true, false, "Already exists: CPF");
    }

    @Test
    void saveWithDuplicatedEmailThrowsDataIntegrityViolationException() {
        assertSaveConflict(false, true, "Already exists: EMAIL");
    }

    @Test
    void saveWithDuplicatedCpfAndEmailThrowsDataIntegrityViolationException() {
        assertSaveConflict(true, true, "Already exists: CPF and EMAIL");
    }

    @Test
    void deleteWithOpenOrProceedingTicketThrowsDataIntegrityViolationException() {
        Technician technician = createTechnician(1);
        when(technicianRepository.findById(1)).thenReturn(Optional.of(technician));
        when(validator.haveATicketOpenOrProceeding(technician)).thenReturn(true);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.delete(1)
        );

        assertEquals("Is not possible delete technician with tickets OPEN or PROCEEDING", exception.getMessage());
        verify(technicianRepository, never()).save(any());
    }

    @Test
    void deleteWithoutOpenOrProceedingTicketDeactivatesTechnician() {
        Technician technician = createTechnician(1);
        when(technicianRepository.findById(1)).thenReturn(Optional.of(technician));
        when(validator.haveATicketOpenOrProceeding(technician)).thenReturn(false);

        technicianService.delete(1);

        assertFalse(technician.getActive());
        verify(technicianRepository).save(technician);
        verify(technicianRepository, never()).delete(any());
    }

    @Test
    void deleteWithNonExistingIdThrowsObjectNotFoundException() {
        when(technicianRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> technicianService.delete(99)
        );

        assertEquals("Object Not Found", exception.getMessage());
        verify(technicianRepository, never()).save(any());
    }

    @Test
    void updateWithNonExistingIdThrowsObjectNotFoundException() {
        TechnicianRequestDTO request = createRequest();
        when(technicianRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> technicianService.update(99, request)
        );

        assertEquals("Object Not Found!", exception.getMessage());
        verify(technicianRepository, never()).save(any());
    }

    @Test
    void findAllReturnsDtoListConvertedByMapper() {
        Technician firstTechnician = createTechnician(1);
        Technician secondTechnician = createTechnician(2);
        secondTechnician.setName("Maria");
        secondTechnician.setCpf("99988877766");
        secondTechnician.setEmail("maria@email.com");

        TechnicianResponseDTO firstDto = new TechnicianResponseDTO(firstTechnician);
        TechnicianResponseDTO secondDto = new TechnicianResponseDTO(secondTechnician);

        when(technicianRepository.findAll()).thenReturn(List.of(firstTechnician, secondTechnician));
        when(mapper.toDTO(firstTechnician)).thenReturn(firstDto);
        when(mapper.toDTO(secondTechnician)).thenReturn(secondDto);

        List<TechnicianResponseDTO> result = technicianService.findAll();

        assertEquals(2, result.size());
        assertEquals("Higor", result.get(0).getName());
        assertEquals("Maria", result.get(1).getName());
        verify(technicianRepository).findAll();
    }

    @Test
    void updateWithSamePasswordKeepsOldPasswordWithoutEncoding() {
        Technician oldTechnician = createTechnician(1);
        TechnicianRequestDTO request = createRequest();
        request.setPassword("encoded-password");
        request.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, request);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", oldTechnician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verifyNoInteractions(passwordEncoder);
        verify(mapper).updateFromDTO(oldTechnician, request);
        verify(technicianRepository).save(oldTechnician);
    }

    @Test
    void updateWithDifferentPasswordEncodesNewPassword() {
        Technician oldTechnician = createTechnician(1);
        TechnicianRequestDTO request = createRequest();
        request.setPassword("new-raw-password");
        request.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(passwordEncoder.encode("new-raw-password")).thenReturn("new-encoded-password");
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, request);

        assertEquals(1, result.getId());
        assertEquals("new-encoded-password", oldTechnician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verify(passwordEncoder).encode("new-raw-password");
        verify(mapper).updateFromDTO(oldTechnician, request);
        verify(technicianRepository).save(oldTechnician);
    }

    @Test
    void updateChangingEmailToExistingOneThrowsDataIntegrityViolationException() {
        TechnicianRequestDTO request = createRequest();
        request.setPassword("encoded-password");
        request.setEmail("maria@email.com");

        assertUpdateConflict(request, false, true, "Already exists: EMAIL");
    }

    @Test
    void updateChangingCpfToExistingOneThrowsDataIntegrityViolationException() {
        TechnicianRequestDTO request = createRequest();
        request.setPassword("encoded-password");
        request.setCpf("99988877766");

        assertUpdateConflict(request, true, false, "Already exists: CPF");
    }

    @Test
    void updateWithoutChangingEmailOrCpfSkipsConflictCheckAndSaves() {
        Technician oldTechnician = createTechnician(1);
        TechnicianRequestDTO request = createRequest();
        request.setName("Higor Amaral");
        request.setPassword("encoded-password");
        request.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, request);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verifyNoInteractions(validator);
        verify(mapper, never()).toEntity(any());
        verify(mapper).updateFromDTO(oldTechnician, request);
        verify(technicianRepository).save(oldTechnician);
    }

    @Test
    void updateChangingEmailAndCpfToAvailableValuesChecksConflictsAndSaves() {
        Technician oldTechnician = createTechnician(1);
        TechnicianRequestDTO request = createRequest();
        request.setCpf("99988877766");
        request.setEmail("maria@email.com");
        request.setPassword("encoded-password");
        request.addProfile(Profile.TECHNICIAN);
        Technician changedTechnician = createTechnician(1);
        changedTechnician.setCpf(request.getCpf());
        changedTechnician.setEmail(request.getEmail());
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(mapper.toEntity(request)).thenReturn(changedTechnician);
        when(validator.cpfExists(changedTechnician)).thenReturn(false);
        when(validator.emailExists(changedTechnician)).thenReturn(false);
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, request);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verify(validator).cpfExists(changedTechnician);
        verify(validator).emailExists(changedTechnician);
        verify(mapper).updateFromDTO(oldTechnician, request);
        verify(technicianRepository).save(oldTechnician);
    }

    private TechnicianRequestDTO createRequest() {
        TechnicianRequestDTO request = new TechnicianRequestDTO();
        request.setName("Higor");
        request.setCpf("11122233344");
        request.setEmail("higor@email.com");
        request.setPassword("raw-password");
        return request;
    }

    private Technician createTechnician(Integer id) {
        return new Technician(id, "Higor", "11122233344", "higor@email.com", "encoded-password");
    }

    private void assertSaveConflict(boolean cpfExists, boolean emailExists, String expectedMessage) {
        TechnicianRequestDTO request = createRequest();
        Technician technician = createTechnician(1);

        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(request)).thenReturn(technician);
        when(validator.cpfExists(technician)).thenReturn(cpfExists);
        when(validator.emailExists(technician)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.save(request)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(technicianRepository, never()).save(any());
    }

    private void assertUpdateConflict(TechnicianRequestDTO request, boolean cpfExists, boolean emailExists, String expectedMessage) {
        Technician oldTechnician = createTechnician(1);
        Technician changedTechnician = createTechnician(1);
        changedTechnician.setCpf(request.getCpf());
        changedTechnician.setEmail(request.getEmail());

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(mapper.toEntity(request)).thenReturn(changedTechnician);
        when(validator.cpfExists(changedTechnician)).thenReturn(cpfExists);
        when(validator.emailExists(changedTechnician)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.update(1, request)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(technicianRepository, never()).save(any());
        verify(mapper, never()).updateFromDTO(any(), any());
    }

    @Test
    void updateChangingOnlyCpfChecksCandidateWithSameIdAndSavesNewProfiles() {
        Technician oldTechnician = createTechnician(1);
        TechnicianRequestDTO requestDTO = createRequest();
        requestDTO.setCpf("99988877766");
        requestDTO.setPassword("encoded-password");
        requestDTO.addProfile(Profile.TECHNICIAN);
        requestDTO.addProfile(Profile.ADMIN);
        Technician candidate = createTechnician(null);
        candidate.setCpf(requestDTO.getCpf());
        TechnicianResponseDTO response = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(mapper.toEntity(requestDTO)).thenReturn(candidate);
        when(validator.cpfExists(candidate)).thenReturn(false);
        when(validator.emailExists(candidate)).thenReturn(false);
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(response);

        TechnicianResponseDTO result = technicianService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals(1, candidate.getId());
        assertEquals(Set.of(Profile.TECHNICIAN, Profile.ADMIN), oldTechnician.getProfiles());
        verify(technicianRepository).save(oldTechnician);
    }
}