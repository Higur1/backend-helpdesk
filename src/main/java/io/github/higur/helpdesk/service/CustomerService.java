package io.github.higur.helpdesk.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.dtos.PersonIdentity;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
import io.github.higur.helpdesk.domain.enums.Profile;
import io.github.higur.helpdesk.domain.mapping.CustomerMapper;
import io.github.higur.helpdesk.domain.validator.CustomerValidation;
import io.github.higur.helpdesk.repository.CustomerRepository;
import io.github.higur.helpdesk.service.exceptions.DataIntegrityViolationException;
import io.github.higur.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    private final CustomerMapper mapper;

    private final CustomerValidation validator;

    private final BCryptPasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper mapper, CustomerValidation validator, BCryptPasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.mapper = mapper;
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
    }

    public CustomerResponseDTO find(Integer id) {
        return new CustomerResponseDTO(
                customerRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"))
        );
    }

    public Page<CustomerResponseDTO> findAll(boolean active, String search, Pageable pageable) {
        return customerRepository.findByActiveAndNameContainingIgnoreCase(active, search == null ? "" : search, pageable).map(mapper::toDTO);
    }

    @CacheEvict(value = "customers", allEntries = true)
    @Transactional
    public CustomerResponseDTO save(CustomerRequestDTO customerRequestDTO) {
        List<String> conflicts = collectConflicts(customerRequestDTO, null);
        if (!conflicts.isEmpty()){
            throw new DataIntegrityViolationException("Already exists: "+ String.join(" and ", conflicts));
        }
        customerRequestDTO.setPassword(passwordEncoder.encode(customerRequestDTO.getPassword()));
        Customer customer = mapper.toEntity(customerRequestDTO);
        return mapper.toDTO(customerRepository.save(customer));
    }

    @CacheEvict(value = "customers", allEntries = true)
    public CustomerResponseDTO update(Integer id, CustomerUpdateDTO customerUpdateDTO) {
        Customer oldCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));

        oldCustomer.setProfiles(Set.of(Profile.CUSTOMER));

        mapper.updateFromDTO(oldCustomer, customerUpdateDTO);

        return mapper.toDTO(customerRepository.save(oldCustomer));
    }

    @CacheEvict(value = "customers", allEntries = true)
    public void correctCpf(Integer id, String cpf) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));
        if (!customer.getCpf().equals(cpf)
                && customerRepository.findByCpf(IdentityNormalizer.cpf(cpf)).isPresent()) {
            throw new DataIntegrityViolationException("Already exists: CPF");
        }
        customer.setCpf(cpf);
        customerRepository.save(customer);
    }

    @CacheEvict(value = "customers", allEntries = true)
    public void reactivate(Integer id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));
        customer.setActive(true);
        customerRepository.save(customer);
    }

    @CacheEvict(value = "customers", allEntries = true)
    public void delete(Integer id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ObjectNotFoundException("Object Not Found!"));
        if (validator.haveATicketOpenOrProceeding(customer)) {
            throw new DataIntegrityViolationException("Is not possible delete customer with tickets OPEN or PROCEEDING");
        }
        customer.setActive(false);
        customerRepository.save(customer);
    }

    private List<String> collectConflicts(PersonIdentity data, Integer id) {
        return Stream.of(
                data.getCpf() != null && validator.cpfExists(data, id) ? "CPF" : null,
                data.getEmail() != null && validator.emailExists(data, id) ? "EMAIL" : null
        ).filter(Objects::nonNull).collect(Collectors.toList());
    }
}
