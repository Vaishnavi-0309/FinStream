package com.example.PayLedger.dto;


import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserDto {

    private String firstName;
    private String lastName;
    //    private String userName;
    private String gender;
    private String address;
    private String state;
    private String email;
    private String phoneNumber;
    private String password;
    private String accountNumber;
}

