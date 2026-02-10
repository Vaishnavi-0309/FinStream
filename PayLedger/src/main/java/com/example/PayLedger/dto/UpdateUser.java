package com.example.PayLedger.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUser {

    private String firstName;
    private String lastName;
    private String gender;
    private String address;
    private String state;
    private String phoneNumber;
    private String email;
}

