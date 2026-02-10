package com.example.PayLedger.model;

import com.example.PayLedger.dto.AccountDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankResponse {
    private String responseCode;
    private  String responseMessage;
    private AccountDto accountDto;
}
