package com.example.PayLedger.service.interf;


import com.example.PayLedger.dto.CreditDebitRequest;
import com.example.PayLedger.dto.EmailDetails;
import com.example.PayLedger.dto.LoginDto;
import com.example.PayLedger.dto.TransferDto;
import com.example.PayLedger.model.User;

public interface EmailService {

    void sendEmailAlert(EmailDetails emailDetails);
    void registerEmail(User savedUser);
    void emailExpriesInNDays(LoginDto user, String otp, String alert);
    void passwordExpired(LoginDto user, String alert);
    void otpToLogin(LoginDto user, String otp);
    void creditEmail(User userToCredit, CreditDebitRequest request);
    void debitAmount(User userToDebit, CreditDebitRequest request);
    void transferEmail(User fromUser, User toUser, TransferDto transferData);
}
