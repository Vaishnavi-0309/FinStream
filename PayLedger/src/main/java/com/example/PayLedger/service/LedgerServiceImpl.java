package com.example.PayLedger.service;


import com.example.PayLedger.dto.TransactionDetailsDto;
import com.example.PayLedger.entity.Account;
import com.example.PayLedger.entity.Ledger;
import com.example.PayLedger.repository.AccountRepository;
import com.example.PayLedger.repository.TransactionRepository;
import com.example.PayLedger.repository.UserRepository;
import com.example.PayLedger.service.interf.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class LedgerServiceImpl implements LedgerService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<TransactionDetailsDto> getTransactionByUser(String accountNumber) {
        Account account=accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with the account number"));
//        Account foundAccount=accountRepository.findByAccountNumber(accountNumber);
        return transactionRepository.findTransactionByAccountNumber(accountNumber);
    }

    @Override
    public void recordTransaction(Account counterpart,String type, double amount, LocalDateTime transactionDateTime
            ,Account account) {
        Account accountReq=accountRepository.findByAccountNumber(account.getAccountNumber())
                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
                        +account.getAccountNumber()));


        //save transaction details
        Ledger ledger=new Ledger();
        ledger.setCounterpart(counterpart);
        ledger.setTransactionType(type);
        ledger.setAmount(amount);
        ledger.setTransactionDate(transactionDateTime);
        ledger.setAccount(account);
        transactionRepository.save(ledger);
    }
}
