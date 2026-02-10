package com.example.PayLedger.service;


import com.Transaction.Debit_Credit.Utils.AccountUtils;
import com.Transaction.Debit_Credit.dto.*;
import com.Transaction.Debit_Credit.model.Account;
import com.Transaction.Debit_Credit.model.BankResponse;
import com.Transaction.Debit_Credit.model.User;
import com.Transaction.Debit_Credit.repository.AccountRepository;
import com.Transaction.Debit_Credit.repository.TransactionRepository;
import com.Transaction.Debit_Credit.repository.UserRepository;
import com.Transaction.Debit_Credit.service.*;
import com.example.PayLedger.service.interf.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Autowired
    private JwtService jwtService;

    @Autowired
    AuthenticationManager authenticationManager;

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

    private HashMap<String, String> otpStore = new HashMap<>();

    // account creation
    @Override
    public BankResponse createAccount(RegisterUserDto registerUserDto) {


        if(userRepository.existsByEmail(registerUserDto.getEmail())){
            System.out.println(registerUserDto.getEmail());
            System.out.println(userRepository.existsByEmail(registerUserDto.getEmail()));
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_EXISTS_MESSAGE)
                    .accountDto(null)
                    .build();

        }

        User newUser = User.builder()
                .firstName(registerUserDto.getFirstName())
                .lastName(registerUserDto.getLastName())
//                .userName(registerUserDto.getUserName())
                .gender(registerUserDto.getGender())
                .address(registerUserDto.getAddress())
                .state(registerUserDto.getState())
                .accountNumber(AccountUtils.generateAccountNumber())
                .accountBalance(0.0)
                .email(registerUserDto.getEmail())
                .phoneNumber(registerUserDto.getPhoneNumber())
                .password(encoder.encode(registerUserDto.getPassword()))
                .passwordExpiration(LocalDateTime.now().plusDays(90))
                .status("ACTIVE")
                .build();

        User savedUser= userRepository.save(newUser);

        Account account=Account.builder()
                .accountHolderName(savedUser.getFirstName()+" "+savedUser.getLastName())
                .accountNumber(savedUser.getAccountNumber())
                .balance(savedUser.getAccountBalance())
                .user(savedUser)
                .build();

        accountRepository.save(account);



        //Email Alert
//        EmailDetails emailDetails=EmailDetails.builder()
//                .recipient(savedUser.getEmail())
//                .subject("ACCOUNT CREATION")
//                .messageBody("Congratulations! Your Account has been successfully created.\nYour " +
//                        "Account Details: \n" +
//                        "Account Name: "+savedUser.getFirstName()+" "+savedUser.getLastName()+" "+"\nAccount Number: "+savedUser.getAccountNumber())
//
//                .build();
//        emailService.sendEmailAlert(emailDetails);

        emailService.registerEmail(savedUser);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREATION_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREATION_MESSAGE)
                .accountDto(AccountDto.builder()
                        .accountHolderName(savedUser.getFirstName()+" "+savedUser.getLastName())
                        .accountNumber(savedUser.getAccountNumber())
                        .balance(savedUser.getAccountBalance())
                        .build())
                .build();



    }

    public ResponseEntity<?> login(LoginDto user)
    {
        try{
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(),
                            user.getPassword()));
            if(authentication.isAuthenticated())
            {
                String token = jwtService.generateToken(user.getEmail());
                User loggedUser=userRepo.findByEmail(user.getEmail());
                if(loggedUser==null)
                {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Not Found");
                }
                if(loggedUser.getStatus().equals("INACTIVE"))
                {
                    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Password expired.\nChange your password");
                }

                String otp = generateOtp(user.getEmail());

                long daysUntilExpiration = loggedUser.getDaysUntilExpiration();
                System.out.println("\n\n\n\n"+daysUntilExpiration);
                String alert = "Login successful";
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("accountNo", loggedUser.getAccountNumber());
                response.put("email", user.getEmail());
                response.put("phoneNumber", loggedUser.getPhoneNumber());
                response.put("name", loggedUser.getFirstName()+" "+ loggedUser.getLastName());
                response.put("otp", otp);
                if(daysUntilExpiration<=3 && daysUntilExpiration>0)
                {
                    alert = "Your password expires in "+ daysUntilExpiration+"days. Please update it soon";
//                    EmailDetails emailDetails = EmailDetails.builder()
//                            .recipient(user.getEmail())
//                            .subject("OTP")
//                            .messageBody("OTP to login to your account is "+ otp)
//                            .build();
//                    emailService.sendEmailAlert(emailDetails);
//
//                    EmailDetails emailDetails1 = EmailDetails.builder()
//                            .recipient(user.getEmail())
//                            .subject("Password Expiration Alert")
//                            .messageBody(alert)
//                            .build();
//                    emailService.sendEmailAlert(emailDetails1);

                    emailService.emailExpriesInNDays(user, otp, alert);
                }else if(daysUntilExpiration<=0)
                {
                    alert="Your password has expired. Please reset your password";
//                    EmailDetails emailDetails = EmailDetails.builder()
//                            .recipient(user.getEmail())
//                            .subject("Password Expired")
//                            .messageBody(alert)
//                            .build();
//                    emailService.sendEmailAlert(emailDetails);

                    emailService.passwordExpired(user, alert);
                    loggedUser.setStatus("INACTIVE");
                }
                else
                {
//                    EmailDetails emailDetails = EmailDetails.builder()
//                            .recipient(user.getEmail())
//                            .subject("OTP")
//                            .messageBody("OTP to login to your account is "+ otp)
//                            .build();
//                    emailService.sendEmailAlert(emailDetails);

                    emailService.otpToLogin(user, otp);
                }
                response.put("alert", alert);
                return ResponseEntity.ok(response);

                //return jwtService.generateToken(user.getEmail());
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Not Found");
            //return "Login Failed";
        }catch(Exception e)
        {
            System.out.println(e.getLocalizedMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Not Found");
            //return "Login Failed";
        }
    }

    public String generateOtp(String email)
    {
        User loggedUser=userRepo.findByEmail(email);
        if(loggedUser==null)
        {
            return "User not found";
        }
        Random random = new Random();
        String otp = String.format("%06d", random.nextInt(999999));
        otpStore.put(email, otp);
        return otp;
    }

    public boolean validateOTP(OtpDto otpDto)
    {
        String email = otpDto.getEmail();
        String otp = otpDto.getOtp();
        String storedOtp = otpStore.get(email);
        if(storedOtp!=null && storedOtp.equals(otp))
        {
            otpStore.remove(email);
            return true;
        }
        return false;
    }

    @Override
    public boolean changePassword(LoginDto loginDto) {
        String email = loginDto.getEmail();
        User user = userRepo.findByEmail(email);
        user.setPassword(encoder.encode(loginDto.getPassword()));
        user.setPasswordExpiration(LocalDateTime.now().plusDays(90));
        user.setStatus("ACTIVE");
        try{
            userRepo.save(user);
            return true;
        }catch (Exception e)
        {
            return false;
        }
    }

    public ResponseEntity<String> updatePassword(ChangePassword changePassword)
    {
        User user = userRepo.findByEmail(changePassword.getEmail());
        if(user==null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        if(!encoder.matches(changePassword.getCurrentPassword(), user.getPassword()))
        {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Current password is incorrect");
        }

        if(!changePassword.getNewPassword().equals(changePassword.getConfirmPassword()))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("New password and confirm password do not match");
        }

        user.setPassword(encoder.encode(changePassword.getNewPassword()));
        user.setPasswordExpiration(LocalDateTime.now().plusDays(90));
        user.setStatus("ACTIVE");
        userRepo.save(user);
        return ResponseEntity.ok("Password changed successfully");
    }

    @Override
    public BankResponse getAccountByPhoneNumber(String phoneNumber) {
        return null;
    }

    // find account by account number and get balance amount details
    @Override
    public Double balanceCheck(EnquiryRequest request) {
        boolean isAccountExists=userRepository.existsByAccountNumber(request.getAccountNumber());
        User foundUser=userRepository.findByAccountNumber(request.getAccountNumber());
        return foundUser.getAccountBalance();
    }

    // name enquiry, given account number
    public String nameEnquiry(EnquiryRequest request){
        boolean isAccountExists=userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!isAccountExists){
            return AccountUtils.ACCOUNT_DOESNOT_EXISTS_MESSAGE;
        }
        User foundUser=userRepository.findByAccountNumber(request.getAccountNumber());
        return foundUser.getFirstName()+" "+foundUser.getLastName();
    }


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

        //Email Alert
//        EmailDetails emailDetails=EmailDetails.builder()
//                .recipient(userToCredit.getEmail())
//                .subject("ACCOUNT CREDITED")
//                .messageBody("Your Account has been credited with Rs."+request.getAmount()+".\nYour Account Details: \n" +
//                        "Account Name: "+userToCredit.getFirstName()+" "+userToCredit.getLastName()+" "+"\nAccount Number: "+userToCredit.getAccountNumber()+
//                        "\nBalance Amount: "+userToCredit.getAccountBalance())
//
//                .build();
//        emailService.sendEmailAlert(emailDetails);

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



        //Email Alert
//        EmailDetails emailDetails=EmailDetails.builder()
//                .recipient(userToDebit.getEmail())
//                .subject("ACCOUNT DEBITED")
//                .messageBody("Your Account has been debited with Rs."+request.getAmount()+".\nYour Account Details: \n" +
//                        "Account Name: "+userToDebit.getFirstName()+" "+userToDebit.getLastName()+" "+"\nAccount Number: "+userToDebit.getAccountNumber()+
//                        "\nBalance Amount: "+userToDebit.getAccountBalance())
//
//                .build();
//        emailService.sendEmailAlert(emailDetails);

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

        //Email Alert to from_user
//        EmailDetails emailDetails1=EmailDetails.builder()
//                .recipient(fromUser.getEmail())
//                .subject("ACCOUNT DEBITED")
//                .messageBody("You have transferred an amount of Rs."+transferData.getAmountToTransfer()+"." +
//                        "to"+toUser.getFirstName()+" "+toUser.getLastName()+" "+"\nYour Account Details: \n" +
//                        "Account Name: "+fromUser.getFirstName()+" "+fromUser.getLastName()+" "+"\nAccount Number: "+fromUser.getAccountNumber()+
//                        "\nBalance Amount: "+fromUser.getAccountBalance())
//                .build();
//        emailService.sendEmailAlert(emailDetails1);

        //Email Alert to to_user
//        EmailDetails emailDetails2=EmailDetails.builder()
//                .recipient(toUser.getEmail())
//                .subject("ACCOUNT CREDITED")
//                .messageBody("Your Account has been credited with Rs."+transferData.getAmountToTransfer()+". by "+
//                        fromUser.getFirstName()+" "+fromUser.getLastName()+" "+
//                        "\nYour Account Details: \n" +
//                        "Account Name: "+toUser.getFirstName()+" "+toUser.getLastName()+" "+"\nAccount Number: "+toUser.getAccountNumber()+
//                        "\nBalance Amount: "+toUser.getAccountBalance())
//
//                .build();
//        emailService.sendEmailAlert(emailDetails2);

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



    public List<User> getAllUsers(){
        List<User> listOfUsers =userRepository.findAll();
        return listOfUsers;
    }

    @Override
    public void deleteAccount(String accountNumber) {
        if(!userRepository.existsByAccountNumber(accountNumber)){
            throw new RuntimeException("Account doesnot exists with the account number "+accountNumber);
        }
        accountService.deleteAccount(accountNumber);
        userRepository.deleteByAccountNumber(accountNumber);
        System.out.println("Account has been deleted from user repository");

    }

    public ResponseEntity<String> updateUser(UpdateUser updateUser) {
        try{
            User user = userRepository.findByEmail(updateUser.getEmail());
            if(user==null){
                System.out.println(updateUser.getEmail());
                System.out.println(userRepository.existsByEmail(updateUser.getEmail()));
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account does not exist");
            }

            user.setFirstName(updateUser.getFirstName());
            user.setLastName(updateUser.getLastName());
            user.setGender(updateUser.getGender());
            user.setAddress(updateUser.getAddress());
            user.setState(updateUser.getState());
            user.setEmail(updateUser.getEmail());
            user.setPhoneNumber(updateUser.getPhoneNumber());

            userRepository.save(user);
            return ResponseEntity.ok("Details updated successfully");

        }catch (Exception e)
        {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Try updating after some time");
        }
    }
}
