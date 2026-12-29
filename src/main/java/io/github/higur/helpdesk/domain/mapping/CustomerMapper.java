package io.github.higur.helpdesk.domain.mapping;

import io.github.higur.helpdesk.domain.Customer;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerRequestDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerResponseDTO;
import io.github.higur.helpdesk.domain.dtos.customerDTO.CustomerUpdateDTO;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public CustomerResponseDTO toDTO(Customer customer) {
        CustomerResponseDTO dto = new CustomerResponseDTO(
                customer.getId(),
                customer.getName(),
                customer.getCpf(),
                customer.getEmail(),
                customer.getProfiles(),
                customer.getCreatedAt(),
                customer.getActive()
        );
        dto.setDepartment(customer.getDepartment());
        dto.setPhone(customer.getPhone());
        dto.setWorkplace(customer.getWorkplace());
        return dto;
    }

    public Customer toEntity(CustomerRequestDTO customerRequestDTO) {
        Customer customer = new Customer(
                customerRequestDTO.getName(),
                customerRequestDTO.getCpf(),
                customerRequestDTO.getEmail(),
                customerRequestDTO.getPassword()
        );
        customer.setDepartment(customerRequestDTO.getDepartment());
        customer.setPhone(customerRequestDTO.getPhone());
        customer.setWorkplace(customerRequestDTO.getWorkplace());
        return customer;
    }

    public void updateFromDTO(Customer oldCustomer, CustomerUpdateDTO customerUpdateDTO){
        oldCustomer.setName(customerUpdateDTO.getName());
        oldCustomer.setDepartment(customerUpdateDTO.getDepartment());
        oldCustomer.setPhone(customerUpdateDTO.getPhone());
        oldCustomer.setWorkplace(customerUpdateDTO.getWorkplace());
    }
}
