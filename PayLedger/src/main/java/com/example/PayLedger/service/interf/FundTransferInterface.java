package com.example.PayLedger.service.interf;

import com.example.PayLedger.dto.CreditDebitRequest;
import com.example.PayLedger.dto.TransferDto;
import com.example.PayLedger.entity.BankResponse;

public interface FundTransferInterface {
    BankResponse creditAmount(CreditDebitRequest request);
    BankResponse debitAmount(CreditDebitRequest request);
    BankResponse transfer(TransferDto transferDto);
}
