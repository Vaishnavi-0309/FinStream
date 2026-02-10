package com.example.PayLedger.service.interf;



import com.Transaction.Debit_Credit.dto.*;
import com.Transaction.Debit_Credit.model.BankResponse;
import com.Transaction.Debit_Credit.model.User;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserService {

    // data -> service(dto) -> impl((accountDto -> account), and methods of service layer) -> repo(account)
    BankResponse createAccount(RegisterUserDto RegisterUserDto);
    BankResponse getAccountByPhoneNumber(String phoneNumber);

    //BankResponse oldAccount(RegisterUserDto registerUserDto);

    ResponseEntity<?> login(LoginDto user);
//    void deleteAccount(Long id);

    Double balanceCheck(EnquiryRequest enquiryRequest);
    String nameEnquiry(EnquiryRequest enquiryRequest);
    BankResponse creditAmount(CreditDebitRequest request);
    BankResponse debitAmount(CreditDebitRequest request);
    BankResponse transfer(TransferDto transferDto);
    List<User> getAllUsers();
    void deleteAccount(String accountNumber);
    ResponseEntity<String> updateUser(UpdateUser updateUser);
    boolean validateOTP(OtpDto otpDto);
    String generateOtp(String email);
    boolean changePassword(LoginDto loginDto);
    ResponseEntity<String> updatePassword(ChangePassword changePassword);

    //BankResponse updateAccount(RegisterUserDto registerUserDto);
}