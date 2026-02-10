package com.example.PayLedger.service;


import com.Transaction.Debit_Credit.dto.TransactionDetailsDto;
import com.Transaction.Debit_Credit.model.Account;
import com.Transaction.Debit_Credit.model.Ledger;
import com.Transaction.Debit_Credit.repository.AccountRepository;
import com.Transaction.Debit_Credit.repository.TransactionRepository;
import com.Transaction.Debit_Credit.repository.UserRepository;
import com.Transaction.Debit_Credit.service.LedgerService;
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
