
package com.transactive.service;

import com.transactive.entity.BankAccount;
import com.transactive.entity.User;
import com.transactive.repository.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class BankAccountService {

    private final BankAccountRepository accountRepository;

    public BankAccountService(BankAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public BankAccount createAccount(User user) {

        BankAccount account = new BankAccount();

        account.setAccountNumber("TL" + System.currentTimeMillis());
        account.setBalance(BigDecimal.ZERO);
        account.setAccountType("SAVINGS");
        account.setStatus("ACTIVE");
        account.setUser(user);

        return accountRepository.save(account);
    }

    public Optional<BankAccount> getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }
}
