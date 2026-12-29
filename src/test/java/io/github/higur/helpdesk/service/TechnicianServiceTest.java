package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Technician;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianRequestDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianResponseDTO;
import io.github.higur.helpdesk.domain.dtos.technicianDTO.TechnicianUpdateDTO;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

        when(validator.cpfExists(request, null)).thenReturn(false);
        when(validator.emailExists(request, null)).thenReturn(false);
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(request)).thenReturn(technician);
        when(technicianRepository.save(technician)).thenReturn(technician);
        when(mapper.toDTO(technician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.save(request);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", request.getPassword());
        verify(passwordEncoder).encode("raw-password");
        verify(technicianRepository).save(technician);
    }

    @Test
    void saveWithCustomerProfileThrowsDataIntegrityViolationException() {
        TechnicianRequestDTO request = createRequest();
        request.addProfile(Profile.CUSTOMER);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.save(request)
        );

        assertEquals("Technician cannot have CUSTOMER profile", exception.getMessage());
        verify(technicianRepository, never()).save(any());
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
        TechnicianUpdateDTO update = createUpdate();
        when(technicianRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> technicianService.update(99, update)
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

        when(technicianRepository.findByActive(true)).thenReturn(List.of(firstTechnician, secondTechnician));
        when(mapper.toDTO(firstTechnician)).thenReturn(firstDto);
        when(mapper.toDTO(secondTechnician)).thenReturn(secondDto);

        List<TechnicianResponseDTO> result = technicianService.findAll(true);

        assertEquals(2, result.size());
        assertEquals("Higor", result.get(0).getName());
        assertEquals("Maria", result.get(1).getName());
        verify(technicianRepository).findByActive(true);
    }

    @Test
    void updateKeepsPasswordUnchanged() {
        Technician oldTechnician = createTechnician(1);
        TechnicianUpdateDTO update = createUpdate();
        update.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, update);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", oldTechnician.getPassword());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verifyNoInteractions(passwordEncoder);
        verify(mapper).updateFromDTO(oldTechnician, update);
        verify(technicianRepository).save(oldTechnician);
    }

    @Test
    void updateChangingEmailToExistingOneThrowsDataIntegrityViolationException() {
        TechnicianUpdateDTO update = createUpdate();
        update.setEmail("maria@email.com");

        assertUpdateConflict(update, false, true, "Already exists: EMAIL");
    }

    @Test
    void updateChangingCpfToExistingOneThrowsDataIntegrityViolationException() {
        TechnicianUpdateDTO update = createUpdate();
        update.setCpf("99988877766");

        assertUpdateConflict(update, true, false, "Already exists: CPF");
    }

    @Test
    void updateWithoutChangingEmailOrCpfSkipsConflictCheckAndSaves() {
        Technician oldTechnician = createTechnician(1);
        TechnicianUpdateDTO update = createUpdate();
        update.setName("Higor Amaral");
        update.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, update);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verifyNoInteractions(validator);
        verify(mapper, never()).toEntity(any());
        verify(mapper).updateFromDTO(oldTechnician, update);
        verify(technicianRepository).save(oldTechnician);
    }

    @Test
    void updateChangingEmailAndCpfToAvailableValuesChecksConflictsAndSaves() {
        Technician oldTechnician = createTechnician(1);
        TechnicianUpdateDTO update = createUpdate();
        update.setCpf("99988877766");
        update.setEmail("maria@email.com");
        update.addProfile(Profile.TECHNICIAN);
        TechnicianResponseDTO expected = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(validator.cpfExists(update, 1)).thenReturn(false);
        when(validator.emailExists(update, 1)).thenReturn(false);
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(expected);

        TechnicianResponseDTO result = technicianService.update(1, update);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.TECHNICIAN), oldTechnician.getProfiles());
        verify(validator).cpfExists(update, 1);
        verify(validator).emailExists(update, 1);
        verify(mapper).updateFromDTO(oldTechnician, update);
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

    private TechnicianUpdateDTO createUpdate() {
        TechnicianUpdateDTO update = new TechnicianUpdateDTO();
        update.setName("Higor");
        update.setCpf("11122233344");
        update.setEmail("higor@email.com");
        return update;
    }

    private Technician createTechnician(Integer id) {
        return new Technician(id, "Higor", "11122233344", "higor@email.com", "encoded-password");
    }

    private void assertSaveConflict(boolean cpfExists, boolean emailExists, String expectedMessage) {
        TechnicianRequestDTO request = createRequest();

        when(validator.cpfExists(request, null)).thenReturn(cpfExists);
        when(validator.emailExists(request, null)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.save(request)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verifyNoInteractions(passwordEncoder);
        verify(mapper, never()).toEntity(any());
        verify(technicianRepository, never()).save(any());
    }

    private void assertUpdateConflict(TechnicianUpdateDTO update, boolean cpfExists, boolean emailExists, String expectedMessage) {
        Technician oldTechnician = createTechnician(1);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(validator.cpfExists(update, 1)).thenReturn(cpfExists);
        when(validator.emailExists(update, 1)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> technicianService.update(1, update)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(technicianRepository, never()).save(any());
        verify(mapper, never()).updateFromDTO(any(), any());
    }

    @Test
    void updateChangingOnlyCpfChecksWithSameIdAndSavesNewProfiles() {
        Technician oldTechnician = createTechnician(1);
        TechnicianUpdateDTO update = createUpdate();
        update.setCpf("99988877766");
        update.addProfile(Profile.TECHNICIAN);
        update.addProfile(Profile.ADMIN);
        TechnicianResponseDTO response = new TechnicianResponseDTO(oldTechnician);

        when(technicianRepository.findById(1)).thenReturn(Optional.of(oldTechnician));
        when(validator.cpfExists(update, 1)).thenReturn(false);
        when(validator.emailExists(update, 1)).thenReturn(false);
        when(technicianRepository.save(oldTechnician)).thenReturn(oldTechnician);
        when(mapper.toDTO(oldTechnician)).thenReturn(response);

        TechnicianResponseDTO result = technicianService.update(1, update);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.TECHNICIAN, Profile.ADMIN), oldTechnician.getProfiles());
        verify(validator).cpfExists(update, 1);
        verify(validator).emailExists(update, 1);
        verify(technicianRepository).save(oldTechnician);
    }
}