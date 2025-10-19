package net.ensah.webservices.controller;

import jakarta.validation.Valid;
import net.ensah.webservices.dao.CustomerDao;
import net.ensah.webservices.dto.CustomerRequestDto;
import net.ensah.webservices.dto.CustomerResponseDto;
import net.ensah.webservices.entity.Customer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class GraphQlController {


    private final CustomerDao dao;

    public GraphQlController(CustomerDao dao) {
        this.dao = dao;
    }

    @QueryMapping
    public List<CustomerResponseDto> allCustomers(){
        return dao.findAll().stream().map(customer ->
                new CustomerResponseDto(
                        customer.getId(),
                        customer.getFirstName(),
                        customer.getLastName()
                        , customer.getEmail())).toList();
    }
    @QueryMapping
    public CustomerResponseDto getCustomerById(@Argument Long id){
        Customer customer = dao.findById(id).orElseThrow(() -> new RuntimeException("Customer with id " + id + " not found"));
        return new  CustomerResponseDto(customer.getId(),customer.getFirstName(),customer.getLastName(),customer.getEmail());
    }

    @MutationMapping
    public CustomerResponseDto saveNewCustomer(@Argument @Valid CustomerRequestDto requestDto){
        Customer customer = Customer.builder()
                .firstName(requestDto.firstName())
                .lastName(requestDto.lastName())
                .email(requestDto.email())
                .password(requestDto.password())
                .build();
        Customer saved = dao.save(customer);
        return new CustomerResponseDto(saved.getId(),saved.getFirstName(),saved.getLastName(),saved.getEmail());
    }
}
