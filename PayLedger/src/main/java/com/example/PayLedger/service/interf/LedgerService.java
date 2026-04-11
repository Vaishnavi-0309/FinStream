package com.example.PayLedger.service.interf;

import com.example.PayLedger.dto.TransactionDetailsDto;
import com.example.PayLedger.entity.Account;

import java.time.LocalDateTime;
import java.util.List;

public interface LedgerService {

    List<TransactionDetailsDto> getTransactionByUser(String accountNumber);
    void recordTransaction(Account counterpart, String type, double amount, LocalDateTime transactionDateTime, Account account);
}
