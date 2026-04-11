package com.example.PayLedger.service;


import com.example.PayLedger.Utils.AccountUtils;
import com.example.PayLedger.dto.*;
import com.example.PayLedger.entity.Account;
import com.example.PayLedger.entity.BankResponse;
import com.example.PayLedger.entity.User;
import com.example.PayLedger.repository.AccountRepository;
import com.example.PayLedger.repository.TransactionRepository;
import com.example.PayLedger.repository.UserRepository;
import com.example.PayLedger.service.interf.*;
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
