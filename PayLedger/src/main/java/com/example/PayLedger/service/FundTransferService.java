package com.example.PayLedger.service;

import com.example.PayLedger.Utils.AccountUtils;
import com.example.PayLedger.dto.AccountDto;
import com.example.PayLedger.dto.CreditDebitRequest;
import com.example.PayLedger.dto.TransferDto;
import com.example.PayLedger.entity.Account;
import com.example.PayLedger.entity.BankResponse;
import com.example.PayLedger.entity.User;
import com.example.PayLedger.repository.AccountRepository;
import com.example.PayLedger.repository.TransactionRepository;
import com.example.PayLedger.repository.UserRepository;
import com.example.PayLedger.service.interf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FundTransferService implements FundTransferInterface {
    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private FraudDetectionService fraudDetectionService;
    // credit amount
    @Override
    public BankResponse creditAmount(CreditDebitRequest request) {
        boolean isAccountExists=userRepository.existsByAccountNumber(request.getAccountNumber());

        if(!isAccountExists){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DOESNOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_DOESNOT_EXISTS_MESSAGE)
                    .accountDto(null)
                    .build();
        }

        // Fraud check
        fraudDetectionService.evaluate(request.getAccountNumber(),"Deposit", request.getAmount());

        //update user repo
        User userToCredit= userRepository.findByAccountNumber(request.getAccountNumber());
        userToCredit.setAccountBalance(userToCredit.getAccountBalance() + request.getAmount());
        userRepository.save(userToCredit);

        //update account repo
        accountService.updateAccount(request.getAccountNumber(), userToCredit.getAccountBalance()
                + request.getAmount());

        // record transaction
        Account account=accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
                        +request.getAccountNumber()));

        ledgerService.recordTransaction(account,"Deposit", request.getAmount(),
                LocalDateTime.now(),account);

        emailService.creditEmail(userToCredit, request);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREDITED_MESSAGE)
                .accountDto(AccountDto.builder()
                        .accountHolderName(userToCredit.getFirstName()+" "+userToCredit.getLastName())
                        .accountNumber(userToCredit.getAccountNumber())
                        .balance(userToCredit.getAccountBalance())
                        .build())
                .build();
    }


    // debit amount
    @Override
    public BankResponse debitAmount(CreditDebitRequest request) {
        boolean isAccountExists=userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!isAccountExists){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DOESNOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_DOESNOT_EXISTS_MESSAGE)
                    .accountDto(null)
                    .build();

        }
        User userToDebit= userRepository.findByAccountNumber(request.getAccountNumber());
        if(userToDebit.getAccountBalance()< request.getAmount()){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_INSUFFICIENT_BALANCE_MESSAGE)
                    .accountDto(null)
                    .build();

        }
        // Fraud check
        fraudDetectionService.evaluate(request.getAccountNumber(), "Withdrawal", request.getAmount());

        // update user repo
        userToDebit.setAccountBalance(userToDebit.getAccountBalance() - request.getAmount());
        userRepository.save(userToDebit);

        //update account repo
        accountService.updateAccount(request.getAccountNumber(),
                userToDebit.getAccountBalance() - request.getAmount());

        //record transaction
        Account account=accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
                        +request.getAccountNumber()));

        ledgerService.recordTransaction(account,"Withdrawn", request.getAmount(),
                LocalDateTime.now(),account);

        emailService.debitAmount(userToDebit, request);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_DEBIT_CODE)
                .responseMessage(AccountUtils.ACCOUNT_DEBITED_MESSAGE)
                .accountDto(AccountDto.builder()
                        .accountHolderName(userToDebit.getFirstName()+" "+userToDebit.getLastName())
                        .accountNumber(userToDebit.getAccountNumber())
                        .balance(userToDebit.getAccountBalance())
                        .build())
                .build();
    }



    // transfer from one account to another
    public BankResponse transfer(TransferDto transferData){
        boolean isAccountExists1=userRepository.existsByAccountNumber(transferData.getTransfer_from());
        if(!isAccountExists1){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DOESNOT_EXISTS_CODE)
                    .responseMessage("Sender "+AccountUtils.ACCOUNT_DOESNOT_EXISTS_MESSAGE)
                    .accountDto(null)
                    .build();

        }


        boolean isAccountExists2=userRepository.existsByAccountNumber(transferData.getTransfer_to());
        if(!isAccountExists2){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DOESNOT_EXISTS_CODE)
                    .responseMessage("Recipient "+AccountUtils.ACCOUNT_DOESNOT_EXISTS_MESSAGE)
                    .accountDto(null)
                    .build();

        }
        User fromUser= userRepository.findByAccountNumber(transferData.getTransfer_from());
        User toUser= userRepository.findByAccountNumber(transferData.getTransfer_to());

        if(fromUser.getAccountBalance()< transferData.getAmountToTransfer()){
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_INSUFFICIENT_BALANCE_MESSAGE)
                    .accountDto(null)
                    .build();
        }

        // Fraud check
        fraudDetectionService.evaluate(transferData.getTransfer_from(), "Transfer", transferData.getAmountToTransfer());

        //adding amount
        toUser.setAccountBalance(toUser.getAccountBalance()+
                transferData.getAmountToTransfer());

        //deducting amount
        fromUser.setAccountBalance(fromUser.getAccountBalance()-
                transferData.getAmountToTransfer());



        // save to repository
        userRepository.save(fromUser);
        userRepository.save(toUser);


        /** for debit **/
        // to update account table
        Account account1=accountRepository.findByAccountNumber(transferData.getTransfer_from())
                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
                        + transferData.getTransfer_from()));
        // to update account table
        Account account2=accountRepository.findByAccountNumber(transferData.getTransfer_to())
                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
                        + transferData.getTransfer_to()));

        account1.setBalance(account1.getBalance()- transferData.getAmountToTransfer());
        // to record transaction
        ledgerService.recordTransaction(account2,"Debit",transferData.getAmountToTransfer()
                ,LocalDateTime.now(),account1);


        /** for credit **/
        // to update account table
//        Account account2=accountRepository.findByAccountNumber(transferData.getTransfer_to())
//                .orElseThrow( ()-> new RuntimeException("Account not found with account number: "
//                        + transferData.getTransfer_to()));

        account2.setBalance(account2.getBalance()+ transferData.getAmountToTransfer());
        // to record transaction
        ledgerService.recordTransaction(account1,"Credit",transferData.getAmountToTransfer()
                ,LocalDateTime.now(),account2);

        emailService.transferEmail(fromUser, toUser, transferData);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_TRANSFER_CODE)
                .responseMessage(AccountUtils.ACCOUNT_TRAN_MESSAGE)
                .accountDto(AccountDto.builder()
                        .accountHolderName(fromUser.getFirstName()+" "+fromUser.getLastName())
                        .accountNumber(fromUser.getAccountNumber())
                        .balance(fromUser.getAccountBalance())
                        .build())
                .build();


    }
}
