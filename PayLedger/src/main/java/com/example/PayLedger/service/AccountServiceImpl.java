package com.example.PayLedger.service;


import com.Transaction.Debit_Credit.dto.AccountDto;
import com.Transaction.Debit_Credit.model.Account;
import com.Transaction.Debit_Credit.repository.AccountRepository;
import com.Transaction.Debit_Credit.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountServiceImpl implements AccountService {


    @Autowired
    private AccountRepository accountRepository;

    @Override
    public Account addAccount(AccountDto accountDto) {
        Account account=new Account();
        account.setBalance(0.0);
        account.setAccountNumber(accountDto.getAccountNumber());
        account.setAccountHolderName(accountDto.getAccountHolderName());
        return accountRepository.save(account);
    }

    @Override
    public void deleteAccount(String accountNumber) {
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with this account number")) ;

        accountRepository.deleteByAccountNumber(accountNumber);
        System.out.println("Account with account number "+accountNumber+" has been deleted");

    }

    public void updateAccount(String accountNumber,double amount){
        Account account=accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with this account number"));
        account.setBalance(amount);
        accountRepository.save(account);
    }

}

