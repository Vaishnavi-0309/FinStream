package com.example.PayLedger.exception;

public class FraudException extends RuntimeException {
    public FraudException(String message) {
        super(message);
    }
}
