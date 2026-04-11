package com.example.PayLedger.controller;
import com.example.PayLedger.dto.*;
import com.example.PayLedger.entity.BankResponse;
import com.example.PayLedger.entity.User;
import com.example.PayLedger.service.interf.FundTransferInterface;
import com.example.PayLedger.service.interf.UserService;
import com.example.PayLedger.dto.EmailDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FundTransferInterface fundTransferInterface;

    // create an account for new users
    @PostMapping("createAccount")
    public BankResponse createAccount(@RequestBody RegisterUserDto registerUserDto){
        return userService.createAccount(registerUserDto);
    }

    //    login the user
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDto user)
    {
        return userService.login(user);
    }

    @PostMapping("otpValidation")
    public boolean otpValidation(@RequestBody OtpDto otpDto)
    {
        return userService.validateOTP(otpDto);
    }

    @PostMapping("forgotPassword")
    public String forgotPassword(@RequestBody EmailDto emailDto)
    {
        return userService.generateOtp(emailDto.getEmail());
    }

    @PutMapping("changePassword")
    public boolean changePassword(@RequestBody LoginDto loginDto)
    {
        return userService.changePassword(loginDto);
    }

    @PutMapping("updatePassword")
    public ResponseEntity<String> updatePassword(@RequestBody ChangePassword changePassword)
    {
        return userService.updatePassword(changePassword);
    }

    // credit account
    @PostMapping("credit")
    public BankResponse creditAmount(@RequestBody CreditDebitRequest request){
        return fundTransferInterface.creditAmount(request);
    }

    // debit account
    @PostMapping("debit")
    public BankResponse debitAmount(@RequestBody CreditDebitRequest request){
        return fundTransferInterface.debitAmount(request);
    }

    //     get all accounts
    @GetMapping("allUsers")
    public List<User> getAllAccounts(){
        return userService.getAllUsers();
    }


    // delete account of a user
    @DeleteMapping("/delete/{accountNumber}")
    public ResponseEntity<String> deleteAccount(@PathVariable String accountNumber){
        userService.deleteAccount(accountNumber);
        return ResponseEntity.ok("Account deleted from the database");
    }

    // balance check
//    @GetMapping("{enquiryRequest}/balanceEnquiry")
//    public EntityModel<BalanceResponse> balanceCheck(@PathVariable EnquiryRequest enquiryRequest){
//        Double res= userService.balanceCheck(enquiryRequest);
//        //WebMvcBuilder link = linkTo(methodOn(this.getClass()).balanceCheck(enquiryRequest));
//        BalanceResponse balanceResponse = new BalanceResponse(res);
//        EntityModel<BalanceResponse> entityModel = EntityModel.of(balanceResponse);
//        entityModel.add(linkTo(methodOn(UserController.class).balanceCheck(enquiryRequest)).withRel("user"));
//        return entityModel;
//    }

    @GetMapping("{enquiryRequest}/balanceEnquiry")
    public Double balanceCheck(@PathVariable EnquiryRequest enquiryRequest){
        return userService.balanceCheck(enquiryRequest);
    }

    // get name of user
    @PostMapping("nameEnquiry")
    public String nameEnquiry(@RequestBody EnquiryRequest enquiryRequest){
        return userService.nameEnquiry(enquiryRequest);
    }

    // transfer from one account to another account
    @PostMapping("transfer")
    public BankResponse transfer(@RequestBody TransferDto transferDto){
        return  fundTransferInterface.transfer(transferDto);
    }

    @PostMapping("payment")
    public BankResponse payment(){
        return null;
    }

    @PutMapping("update")
    public ResponseEntity<String> updateUser(@RequestBody UpdateUser updateUser)
    {
        return userService.updateUser(updateUser);
    }
}
