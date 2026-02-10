package com.example.PayLedger.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class BalanceResponse {
    @JsonProperty("account_balance")
    private Double balance;
}
