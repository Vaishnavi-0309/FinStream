package com.example.PayLedger.controller;


import com.Transaction.Debit_Credit.dto.TransactionDetailsDto;
import com.Transaction.Debit_Credit.service.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ledger")
public class LedgerController {

    @Autowired
    private LedgerService ledgerService;




    @GetMapping("/{accountNumber}")
    public  List<TransactionDetailsDto> getTransactionByUser(@PathVariable String accountNumber){
        return ledgerService.getTransactionByUser(accountNumber);
    }
}
