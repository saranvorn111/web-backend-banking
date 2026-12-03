package saran.spring.banking.service.impl;

import org.springframework.stereotype.Service;
import saran.spring.banking.dto.AccountRequest;
import saran.spring.banking.dto.AccountResponse;
import saran.spring.banking.entity.Account;
import saran.spring.banking.exception.BusinessException;
import saran.spring.banking.exception.DuplicateResourceException;
import saran.spring.banking.exception.ResourceNotFoundException;
import saran.spring.banking.repository.AccountRepository;
import saran.spring.banking.service.AccountService;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse saveAccount(AccountRequest request) {
        if (accountRepository.existsByAccountName(request.accountName())) {
            throw new DuplicateResourceException("Account name already exists: " + request.accountName());
        }
        Account account = new Account();
        account.setAccountName(request.accountName());
        account.setBalance(request.balance());

        return AccountResponse.fromEntity(accountRepository.save(account));
    }

    @Override
    public List<AccountResponse> getAll() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::fromEntity)
                .toList();
    }

    @Override
    public AccountResponse getAccountById(Integer id) {
        return AccountResponse.fromEntity(findAccountOrThrow(id));
    }

    @Override
    public AccountResponse updatedAccount(Integer id, AccountRequest request) {
        Account existingAccount = findAccountOrThrow(id);
        if (accountRepository.existsByAccountNameAndIdNot(request.accountName(), id)) {
            throw new DuplicateResourceException("Account name already exists: " + request.accountName());
        }
        existingAccount.setAccountName(request.accountName());
        existingAccount.setBalance(request.balance());

        return AccountResponse.fromEntity(accountRepository.save(existingAccount));
    }

    @Override
    public void deletedAccount(Integer id) {
        Account account = findAccountOrThrow(id);
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Cannot delete an account that still has money");
        }
        accountRepository.delete(account);
    }

    private Account findAccountOrThrow(Integer id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }
}