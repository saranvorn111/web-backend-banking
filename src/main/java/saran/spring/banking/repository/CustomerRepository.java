package saran.spring.banking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import saran.spring.banking.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
