package com.example.PayLedger.service.interf;

import com.example.PayLedger.dto.AccountDto;
import com.example.PayLedger.model.Account;


import com.example.PayLedger.dto.AccountDto;
import com.example.PayLedger.model.Account;


public interface AccountService {

    Account addAccount(AccountDto accountDto);
    void deleteAccount(String accountNumber);
    void updateAccount(String accountNumber, double amount);
}

