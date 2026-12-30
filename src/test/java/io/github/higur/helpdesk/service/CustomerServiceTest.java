package io.github.higur.helpdesk.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

        when(validation.collectConflicts(request, null)).thenReturn(List.of());
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(mapper.toEntity(request)).thenReturn(customer);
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
        CustomerUpdateDTO updateDTO = createCustomerUpdateDTO();
        when(customerRepository.findById(99)).thenReturn(Optional.empty());

        ObjectNotFoundException exception = assertThrows(
                ObjectNotFoundException.class,
                () -> customerService.update(99, updateDTO)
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

        when(customerRepository.findByActiveAndNameContainingIgnoreCase(eq(true), eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(firstCustomer, secondCustomer)));
        when(mapper.toDTO(firstCustomer)).thenReturn(firstDto);
        when(mapper.toDTO(secondCustomer)).thenReturn(secondDto);

        Page<CustomerResponseDTO> result = customerService.findAll(true, null, PageRequest.of(0, 20));

        assertEquals(2, result.getContent().size());
        assertEquals("Higor", result.getContent().get(0).getName());
        assertEquals("Maria", result.getContent().get(1).getName());
        verify(customerRepository).findByActiveAndNameContainingIgnoreCase(eq(true), eq(""), any(Pageable.class));
    }

    @Test
    void findAllWithActiveFalseAsksRepositoryForDeactivated(){
        when(customerRepository.findByActiveAndNameContainingIgnoreCase(eq(false), eq(""), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        Page<CustomerResponseDTO> result = customerService.findAll(false, null, PageRequest.of(0, 20));

        assertTrue(result.isEmpty());
        verify(customerRepository).findByActiveAndNameContainingIgnoreCase(eq(false), eq(""), any(Pageable.class));
    }

    @Test
    void updateKeepsPasswordUnchanged(){
        Customer oldCustomer = createCustomer(1);
        CustomerUpdateDTO updateDTO = createCustomerUpdateDTO();
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, updateDTO);

        assertEquals(1, result.getId());
        assertEquals("encoded-password", oldCustomer.getPassword());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verifyNoInteractions(passwordEncoder);
        verify(mapper).updateFromDTO(oldCustomer, updateDTO);
        verify(customerRepository).save(oldCustomer);
    }

    @Test
    void updateChangesNameAndSaves(){
        Customer oldCustomer = createCustomer(1);
        CustomerUpdateDTO updateDTO = createCustomerUpdateDTO();
        updateDTO.setName("Higor Hungria");
        CustomerResponseDTO response = new CustomerResponseDTO(oldCustomer);

        when(customerRepository.findById(1)).thenReturn(Optional.of(oldCustomer));
        when(customerRepository.save(oldCustomer)).thenReturn(oldCustomer);
        when(mapper.toDTO(oldCustomer)).thenReturn(response);

        CustomerResponseDTO result = customerService.update(1, updateDTO);

        assertEquals(1, result.getId());
        assertEquals(Set.of(Profile.CUSTOMER), oldCustomer.getProfiles());
        verifyNoInteractions(validation);
        verify(mapper, never()).toEntity(any());
        verify(mapper).updateFromDTO(oldCustomer, updateDTO);
        verify(customerRepository).save(oldCustomer);
    }

    private void assertSaveConflict(boolean cpfExists, boolean emailExists, String expectedMessage) {
        CustomerRequestDTO requestDTO = createCustomerRequestDTO();

        List<String> conflicts = new java.util.ArrayList<>();
        if (cpfExists) conflicts.add("CPF");
        if (emailExists) conflicts.add("EMAIL");
        when(validation.collectConflicts(requestDTO, null)).thenReturn(conflicts);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerService.save(requestDTO)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verifyNoInteractions(passwordEncoder);
        verify(mapper, never()).toEntity(any());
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

    private CustomerUpdateDTO createCustomerUpdateDTO() {
        CustomerUpdateDTO update = new CustomerUpdateDTO();
        update.setName("Higor");
                return update;
    }

    private Customer createCustomer(Integer id) {
        return new Customer(
                id,
                "Higor",
                "11122233344",
                "higor@email.com",
                "encoded-password");
    }

    @Test
    void reactivateSetsActiveTrueAndSaves(){
        Customer customer = createCustomer(1);
        customer.setActive(false);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

        customerService.reactivate(1);

        assertTrue(customer.getActive());
        verify(customerRepository).save(customer);
    }

    @Test
    void correctCpfChangesCpfAndSaves(){
        Customer customer = createCustomer(1);
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(customerRepository.findByCpf("99988877766")).thenReturn(Optional.empty());

        customerService.correctCpf(1, "99988877766");

        assertEquals("99988877766", customer.getCpf());
        verify(customerRepository).save(customer);
    }

    @Test
    void correctCpfToExistingOneThrows(){
        Customer customer = createCustomer(1);
        Customer other = createCustomer(2);
        other.setCpf("99988877766");
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(customerRepository.findByCpf("99988877766")).thenReturn(Optional.of(other));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> customerService.correctCpf(1, "99988877766")
        );

        assertEquals("Already exists: CPF", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }
}
