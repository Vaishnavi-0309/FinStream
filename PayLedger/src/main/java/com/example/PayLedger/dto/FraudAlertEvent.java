package com.example.PayLedger.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FraudAlertEvent {
    private String accountNumber;
    private String transactionType;
    private Double amount;
    private String reason;
    private LocalDateTime detectedAt;
    private String email;
}
