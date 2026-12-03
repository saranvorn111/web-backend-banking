package com.example.banking.service;

import com.example.banking.dto.AccountRequest;
import com.example.banking.dto.AccountResponse;
import com.example.banking.dto.AccountUpdateRequest;
import com.example.banking.exception.BusinessRuleException;
import com.example.banking.exception.DuplicateResourceException;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.model.Account;
import com.example.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    // CREATE
    @Transactional
    public AccountResponse create(AccountRequest request) {
        if (repository.existsByAccountNumber(request.accountNumber())) {
            throw new DuplicateResourceException(
                    "Account number " + request.accountNumber() + " already exists");
        }
        Account account = new Account(
                request.accountNumber(),
                request.ownerName().trim(),
                request.email().trim().toLowerCase(),
                request.balance());
        return AccountResponse.from(repository.save(account));
    }

    // READ all
    public List<AccountResponse> findAll() {
        return repository.findAll().stream().map(AccountResponse::from).toList();
    }

    // READ one
    public AccountResponse findById(Long id) {
        return AccountResponse.from(getAccount(id));
    }

    // UPDATE
    @Transactional
    public AccountResponse update(Long id, AccountUpdateRequest request) {
        Account account = getAccount(id);
        account.setOwnerName(request.ownerName().trim());
        account.setEmail(request.email().trim().toLowerCase());
        account.setStatus(request.status());
        return AccountResponse.from(repository.saveAndFlush(account));
    }

    // DELETE (business rule: only an empty account can be deleted)
    @Transactional
    public void delete(Long id) {
        Account account = getAccount(id);
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessRuleException(
                    "Account can only be deleted when its balance is 0.00 (current: " + account.getBalance() + ")");
        }
        repository.delete(account);
    }

    private Account getAccount(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account with id " + id + " not found"));
    }
}
