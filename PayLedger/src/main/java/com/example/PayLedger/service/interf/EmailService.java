package com.example.PayLedger.service.interf;


import com.example.PayLedger.dto.*;
import com.example.PayLedger.entity.User;

public interface EmailService {

    void sendEmailAlert(EmailDetails emailDetails);
    void registerEmail(User savedUser);
    void emailExpriesInNDays(LoginDto user, String otp, String alert);
    void passwordExpired(LoginDto user, String alert);
    void otpToLogin(LoginDto user, String otp);
    void creditEmail(User userToCredit, CreditDebitRequest request);
    void debitAmount(User userToDebit, CreditDebitRequest request);
    void transferEmail(User fromUser, User toUser, TransferDto transferData);
    void transferFailEmail(User fromUser, User toUser, TransferDto transferData);
    void sendFraudAlertEmail(FraudAlertEvent event);
}
