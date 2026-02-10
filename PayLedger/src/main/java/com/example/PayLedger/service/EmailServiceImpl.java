package com.example.PayLedger.service;


import com.Transaction.Debit_Credit.dto.CreditDebitRequest;
import com.Transaction.Debit_Credit.dto.EmailDetails;
import com.Transaction.Debit_Credit.dto.LoginDto;
import com.Transaction.Debit_Credit.dto.TransferDto;
import com.Transaction.Debit_Credit.model.BankResponse;
import com.Transaction.Debit_Credit.model.User;
import com.Transaction.Debit_Credit.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;


import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Override
    public void sendEmailAlert(EmailDetails emailDetails) {
        try{
            SimpleMailMessage mailMessage=new SimpleMailMessage();
            mailMessage.setFrom(senderEmail);
            mailMessage.setTo(emailDetails.getRecipient());
            mailMessage.setSubject(emailDetails.getSubject());
            mailMessage.setText(emailDetails.getMessageBody());

            javaMailSender.send(mailMessage);
            System.out.println("Mail sent successfully");

        }catch(MailException e){
            throw  new RuntimeException(e);
        }
    }

    @Async
    public void registerEmail(User savedUser)
    {
        EmailDetails emailDetails=EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congratulations! Your Account has been successfully created.\nYour " +
                        "Account Details: \n" +
                        "Account Name: "+savedUser.getFirstName()+" "+savedUser.getLastName()+" "+"\nAccount Number: "+savedUser.getAccountNumber())

                .build();
        sendEmailAlert(emailDetails);
    }

    @Async
    public void emailExpriesInNDays(LoginDto user, String otp, String alert)
    {
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("OTP")
                .messageBody("OTP to login to your account is "+ otp)
                .build();
        sendEmailAlert(emailDetails);

        EmailDetails emailDetails1 = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Password Expiration Alert")
                .messageBody(alert)
                .build();
        sendEmailAlert(emailDetails1);
    }

    @Async
    public void passwordExpired(LoginDto user, String alert)
    {
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Password Expired")
                .messageBody(alert)
                .build();
        sendEmailAlert(emailDetails);
    }

    @Async
    public void otpToLogin(LoginDto user, String otp)
    {
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("OTP")
                .messageBody("OTP to login to your account is "+ otp)
                .build();
        sendEmailAlert(emailDetails);
    }

    @Async
    public void creditEmail(User userToCredit, CreditDebitRequest request)
    {
        EmailDetails emailDetails=EmailDetails.builder()
                .recipient(userToCredit.getEmail())
                .subject("ACCOUNT CREDITED")
                .messageBody("Your Account has been credited with Rs."+request.getAmount()+".\nYour Account Details: \n" +
                        "Account Name: "+userToCredit.getFirstName()+" "+userToCredit.getLastName()+" "+"\nAccount Number: "+userToCredit.getAccountNumber()+
                        "\nBalance Amount: "+userToCredit.getAccountBalance())

                .build();
        sendEmailAlert(emailDetails);
    }

    @Async
    public void debitAmount(User userToDebit, CreditDebitRequest request)
    {
        EmailDetails emailDetails=EmailDetails.builder()
                .recipient(userToDebit.getEmail())
                .subject("ACCOUNT DEBITED")
                .messageBody("Your Account has been debited with Rs."+request.getAmount()+".\nYour Account Details: \n" +
                        "Account Name: "+userToDebit.getFirstName()+" "+userToDebit.getLastName()+" "+"\nAccount Number: "+userToDebit.getAccountNumber()+
                        "\nBalance Amount: "+userToDebit.getAccountBalance())

                .build();
        sendEmailAlert(emailDetails);
    }

    @Async
    public void transferEmail(User fromUser, User toUser, TransferDto transferData)
    {
        EmailDetails emailDetails1=EmailDetails.builder()
                .recipient(fromUser.getEmail())
                .subject("ACCOUNT DEBITED")
                .messageBody("You have transferred an amount of Rs."+transferData.getAmountToTransfer()+"." +
                        "to"+toUser.getFirstName()+" "+toUser.getLastName()+" "+"\nYour Account Details: \n" +
                        "Account Name: "+fromUser.getFirstName()+" "+fromUser.getLastName()+" "+"\nAccount Number: "+fromUser.getAccountNumber()+
                        "\nBalance Amount: "+fromUser.getAccountBalance())
                .build();
        sendEmailAlert(emailDetails1);

        EmailDetails emailDetails2=EmailDetails.builder()
                .recipient(toUser.getEmail())
                .subject("ACCOUNT CREDITED")
                .messageBody("Your Account has been credited with Rs."+transferData.getAmountToTransfer()+". by "+
                        fromUser.getFirstName()+" "+fromUser.getLastName()+" "+
                        "\nYour Account Details: \n" +
                        "Account Name: "+toUser.getFirstName()+" "+toUser.getLastName()+" "+"\nAccount Number: "+toUser.getAccountNumber()+
                        "\nBalance Amount: "+toUser.getAccountBalance())

                .build();
        sendEmailAlert(emailDetails2);
    }
}
