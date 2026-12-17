package saran.spring.banking.contorller;

import org.springframework.web.bind.annotation.*;
import saran.spring.banking.dto.AccountRequest;
import saran.spring.banking.dto.AccountResponse;
import saran.spring.banking.dto.CustomerRequest;
import saran.spring.banking.dto.CustomerResponse;
import saran.spring.banking.service.CustomerService;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public CustomerResponse createCustomer(@RequestBody CustomerRequest customerRequest){
        return customerService.createCustomer(customerRequest);
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerService.getAllCustomer();
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @PutMapping("/{id}")
    public CustomerResponse updatedAccount(@PathVariable Long id, @RequestBody CustomerRequest customerRequest){
        return customerService.updateCustomer(id, customerRequest);
    }

    @DeleteMapping("/{id}")
    public void deletedAccount(@PathVariable Long id){
        customerService.deleteCustomer(id);
    }


}
