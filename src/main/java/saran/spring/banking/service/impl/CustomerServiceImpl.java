package saran.spring.banking.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import saran.spring.banking.dto.CustomerRequest;
import saran.spring.banking.dto.CustomerResponse;
import saran.spring.banking.entity.Customer;
import saran.spring.banking.repository.CustomerRepository;
import saran.spring.banking.service.CustomerService;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest customerRequest) {
        Customer customer = new Customer();
        customer.setFullName(customerRequest.fullName());
        customer.setEmail(customerRequest.email());
        customer.setPhoneNumber(customerRequest.phoneNumber());

        return CustomerResponse.fromCustomerEntity(customerRepository.save(customer));
    }

    @Override
    public List<CustomerResponse> getAllCustomer() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResponse::fromCustomerEntity)
                .toList();
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {
        return CustomerResponse.fromCustomerEntity(findCustomerById(id));
    }

    @Override
    public CustomerResponse updateCustomer(Long id, CustomerRequest customerRequest) {
        Customer exitCustomer = findCustomerById(id);
        exitCustomer.setFullName(customerRequest.fullName());
        exitCustomer.setEmail(customerRequest.email());
        exitCustomer.setPhoneNumber(customerRequest.phoneNumber());

        return CustomerResponse.fromCustomerEntity(customerRepository.save(exitCustomer));

    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepository.delete(findCustomerById(id));

    }

    private Customer findCustomerById(Long id){
        return customerRepository.findById(id).orElseThrow(()-> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Customer not found with id:  " + id
        ));
    }
}
