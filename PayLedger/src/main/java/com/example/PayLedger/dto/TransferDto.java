package com.example.PayLedger.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferDto {
    private String transfer_from;
    private String transfer_to;
    private double amountToTransfer;
    private String idempotencyKey;
}
