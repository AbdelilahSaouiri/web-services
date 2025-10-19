package net.ensah.webservices.grpc;

import io.grpc.stub.StreamObserver;


import net.devh.boot.grpc.server.service.GrpcService;
import net.ensah.webservices.dao.CustomerDao;
import net.ensah.webservices.entity.Customer;
import net.ensah.webservices.stub.*;

import java.util.List;

@GrpcService
public class CustomerService extends CustomerServiceGrpc.CustomerServiceImplBase {

    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    @Override
    public void getAllCustomers(getAllCustomerRequestDto request, StreamObserver<getAllCustomersResponseDto> responseObserver) {

        List<CustomerResponseDto> list = customerDao.findAll().stream().map(
                c -> CustomerResponseDto.newBuilder()
                        .setId(c.getId())
                        .setFirstName(c.getFirstName())
                        .setLastName(c.getLastName())
                        .setEmail(c.getEmail())
                        .build()
        ).toList();

        getAllCustomersResponseDto responseDto= getAllCustomersResponseDto.newBuilder()
                .addAllCustomers(list)
                .build();
        responseObserver.onNext(responseDto);
        responseObserver.onCompleted();

    }

    @Override
    public void getCustomerById(GetCustomerById request, StreamObserver<CustomerResponseDto> responseObserver) {
        Customer customer = customerDao.findById(request.getId()).get();
        CustomerResponseDto build = CustomerResponseDto.newBuilder()
                .setId(customer.getId())
                .setFirstName(customer.getFirstName())
                .setLastName(customer.getLastName())
                .setEmail(customer.getEmail())
                .build();
        responseObserver.onNext(build);
        responseObserver.onCompleted();
    }


    @Override
    public void saveNewCustomer(CustomerRequestDto request, StreamObserver<CustomerResponseDto> responseObserver) {
        Customer customer = Customer.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
        Customer saved = customerDao.save(customer);
        CustomerResponseDto responseDto=CustomerResponseDto.newBuilder()
                .setId(saved.getId())
                .setFirstName(saved.getFirstName())
                .setLastName(saved.getLastName())
                .setEmail(saved.getEmail())
                .build();
        responseObserver.onNext(responseDto);
        responseObserver.onCompleted();
    }
}

