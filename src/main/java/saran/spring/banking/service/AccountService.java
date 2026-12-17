package saran.spring.banking.service;

import org.springframework.stereotype.Service;
import saran.spring.banking.dto.AccountRequest;
import saran.spring.banking.dto.AccountResponse;
import saran.spring.banking.entity.Account;
import saran.spring.banking.repository.AccountRepository;

import java.util.List;

@Service
//@RequiredArgsConstructor
public interface AccountService {
    AccountResponse saveAccount(AccountRequest request);

    List<AccountResponse> getAll();

    AccountResponse getAccountById(Integer id);

    AccountResponse updatedAccount(Integer id, AccountRequest request);

    void deletedAccount(Integer id);

}



