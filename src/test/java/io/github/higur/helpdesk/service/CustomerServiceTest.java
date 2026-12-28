package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.mapping.CustomerMapper;
import io.github.higur.helpdesk.domain.validator.CustomerValidation;
import io.github.higur.helpdesk.repository.CustomerRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper mapper;

    @Mock
    private CustomerValidation validation;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Test
    void findWithExistingIdReturnsDto() {
        Customer customer = createCustomer(1);

        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

        CustomerResponseDTO response = customerService.find(1);

        assertEquals(1, response.getId());
        assertEquals("Higor", response.getName());
        assertEquals("higor@email.com", response.getEmail());
        verify(customerRepository).findById(1);
    }

    @Test
    void findWithNonExistingIdThrowsObjectNoFoundException() {
        when(customerRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> customerService.find(99)
        );

        assertEquals("Object Not Found!", exception.getMessage());
        verify(customerRepository).findById(99);
    }

    @Test
    void saveWithoutConflictsEncodesPasswordSavesAndReturnsDto() {
        CustomerRequestDTO request = createCustomerRequestDTO();

        Customer customer = createCustomer(null);
        Customer savedCustomer = createCustomer(1);
        CustomerResponseDTO response = new CustomerResponseDTO(savedCustomer);

        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(request)).thenReturn(customer);
        when(validation.cpfExists(customer)).thenReturn(false);
        when(validation.emailExists(customer)).thenReturn(false);
        when(customerRepository.save(customer)).thenReturn(savedCustomer);
        when(mapper.toDTO(savedCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.save(request);

        assertEquals(1, result.getId());
        assertEquals("Higor", result.getName());
        assertEquals("higor@email.com", result.getEmail());
        assertEquals("encoded-password", request.getPassword());
        verify(passwordEncoder).encode("raw-password");
        verify(customerRepository).save(customer);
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
    void saveWithDuplicatedCpfAndEmailThrowsDataIntegrityViolationException(){
        assertSaveConflict(true, true, "Already exists: CPF and EMAIL");
    }

    @Test
    void deleteWithOpenOrProceedingTicketThrowsDataIntegrityViolationException(){
        Customer customer = createCustomer(1);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(validation.haveATicketOpenOrProceeding(customer)).thenReturn(true);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerService.delete(1)
        );

        assertEquals("Is not possible delete customer with tickets OPEN or PROCEEDING", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void deleteWithoutOpenOrProceedingTicketDeactivateCustomer(){
        Customer customer = createCustomer(1);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(validation.haveATicketOpenOrProceeding(customer)).thenReturn(false);

        customerService.delete(1);

        assertFalse(customer.getActive());
        verify(customerRepository).save(customer);
        verify(customerRepository, never()).delete(any());
    }

    @Test
    void deleteWithNonExistingIdThrowsObjectNotFoundException(){
        when(customerRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> customerService.delete(99)
        );

        assertEquals("Object Not Found!", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void updateWithNonExistingIdThrowsObjectNotFoundException(){
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        when(customerRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> customerService.update(99, requestDTO)
        );

        assertEquals("Object Not Found!", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void findAllReturnsDtoListConvertedByMapper(){
        Customer firstCustomer = createCustomer(1);
        Customer secondCustomer = createCustomer(2);

        secondCustomer.setName("Maria");
        secondCustomer.setCpf("99988877766");
        secondCustomer.setEmail("maria@email.com");

        CustomerResponseDTO firstDto = new CustomerResponseDTO(firstCustomer);
        CustomerResponseDTO secondDto = new CustomerResponseDTO(secondCustomer);

        when(customerRepository.findAll()).thenReturn(List.of(firstCustomer, secondCustomer));
        when(mapper.toDTO(firstCustomer)).thenReturn(firstDto);
        when(mapper.toDTO(secondCustomer)).thenReturn(secondDto);

        List<CustomerResponseDTO> result = customerService.findAll();

        assertEquals(2, result.size());
        assertEquals("Higor", result.get(0).getName());
        assertEquals("Maria", result.get(1).getName());
        verify(customerRepository).findAll();
    }

    @Test
    void updateWithSamePasswordKeepsOldPasswordWithoutEncoding(){
        Customer oldCustomer = createCustomer(1);
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();

        requestDTO.setPassword("encoded-password");
        requestDTO.addProfile(Profile.CUSTOMER);
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", oldCustomer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verify(mapper).updateFromDTO(oldCustomer, requestDTO);
        verify(customerRepository).save(oldCustomer);
    }

    @Test
    void updateWithDifferentPasswordEncodedNewPassword(){
        Customer oldCustomer = createCustomer(1);
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        requestDTO.setPassword("new-raw-password");
        requestDTO.addProfile(Profile.CUSTOMER);
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(passwordEncoder.encode("new-raw-password")).thenReturn("new-encoded-password");
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals("new-encoded-password", oldCustomer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verify(passwordEncoder).encode("new-raw-password");
        verify(mapper).updateFromDTO(oldCustomer, requestDTO);
        verify(customerRepository).save(oldCustomer);
    }

    @Test
    void updateChangingEmailToExistingOneThrowsDataIntegrityViolationException(){
        CustomerRequestDTO customerRequestDTO = createCustomerRequestDTO();
        customerRequestDTO.setPassword("encoded-password");
        customerRequestDTO.setEmail("maria@email.com");

        assertUpdateConflict(customerRequestDTO, false, true, "Already exists: EMAIL");
    }

    @Test
    void updateChangingCpfToExistingOneThrowsDataIntegrityViolationException(){
        CustomerRequestDTO customerRequestDTO = createCustomerRequestDTO();
        customerRequestDTO.setPassword("encoded-password");
        customerRequestDTO.setCpf("99988877766");

        assertUpdateConflict(customerRequestDTO, true, false, "Already exists: CPF");
    }

    @Test
    void updateWithoutChangingEmailOrCpfSkipsConflictCheckAndSaves(){
        Customer oldCustomer = createCustomer(1);
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        requestDTO.setName("Higor Hungria");
        requestDTO.setPassword("encoded-password");
        requestDTO.addProfile(Profile.CUSTOMER);
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verifyNoInteractions(validation);
        verify(mapper, never()).toEntity(any());
        verify(mapper).updateFromDTO(oldCustomer, requestDTO);
        verify(customerRepository).save(oldCustomer);
    }

    @Test
    void updateChangingEmailAndCpfToAvailableValuesChecksConflictsAndSaves(){
        Customer oldCustomer = createCustomer(1);
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        requestDTO.setCpf("99988877766");
        requestDTO.setEmail("maria@email.com");
        requestDTO.setPassword("encoded-password");
        requestDTO.addProfile(Profile.CUSTOMER);
        Customer changedCustomer = createCustomer(1);
        changedCustomer.setCpf(requestDTO.getCpf());
        changedCustomer.setEmail(requestDTO.getEmail());
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(mapper.toEntity(requestDTO)).thenReturn(changedCustomer);
        when(validation.cpfExists(changedCustomer)).thenReturn(false);
        when(validation.emailExists(changedCustomer)).thenReturn(false);
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verify(validation).cpfExists(changedCustomer);
        verify(validation).emailExists(changedCustomer);
        verify(mapper).updateFromDTO(oldCustomer, requestDTO);
        verify(customerRepository).save(oldCustomer);
    }

    private void assertUpdateConflict(CustomerRequestDTO request, boolean cpfExists, boolean emailExists, String expectedMessage){
        Customer oldCustomer = createCustomer(1);
        Customer changeCustomer = createCustomer(1);
        changeCustomer.setCpf(request.getCpf());
        changeCustomer.setEmail(request.getEmail());

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(mapper.toEntity(request)).thenReturn(changeCustomer);
        when(validation.cpfExists(changeCustomer)).thenReturn(cpfExists);
        when(validation.emailExists(changeCustomer)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerService.update(1, request)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(customerRepository, never()).save(any());
        verify(mapper, never()).updateFromDTO(any(), any());
    }

    @Test
    void updateChangingOnlyEmailChecksCandidateWithSameIdAndSavesNewProfiles(){
        Customer oldCustomer = createCustomer(1);
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        requestDTO.setEmail("higor.hungria@email.com");
        requestDTO.setPassword("encoded-password");
        requestDTO.addProfile(Profile.CUSTOMER);
        requestDTO.addProfile(Profile.ADMIN);
        Customer candidate = createCustomer(null);
        candidate.setEmail(requestDTO.getEmail());
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(mapper.toEntity(requestDTO)).thenReturn(candidate);
        when(validation.cpfExists(candidate)).thenReturn(false);
        when(validation.emailExists(candidate)).thenReturn(false);
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, requestDTO);

        assertEquals(1, result.getId());
        assertEquals(1, candidate.getId());
        assertEquals(Set.of(Profile.CUSTOMER, Profile.ADMIN), oldCustomer.getProfiles());
        verify(customerRepository).save(oldCustomer);
    }

    private void assertSaveConflict(boolean cpfExists, boolean emailExists, String expectedMessage) {
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();
        Customer customer = createCustomer(null);

        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(requestDTO)).thenReturn(customer);
        when(validation.cpfExists(customer)).thenReturn(cpfExists);
        when(validation.emailExists(customer)).thenReturn(emailExists);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerService.save(requestDTO)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    private CustomerRequestDTO createCustomerRequestDTO() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("Higor");
        request.setCpf("11122233344");
        request.setEmail("higor@email.com");
        request.setPassword("raw-password");
        return request;
    }

    private Customer createCustomer(Integer id) {
        return new Customer(
                id,
                "Higor",
                "11122233344",
                "higor@email.com",
                "encoded-password");
    }
}
