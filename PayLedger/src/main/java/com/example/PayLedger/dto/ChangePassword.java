package com.example.PayLedger.dto;


import lombok.Data;

@Data
public class ChangePassword {
    private String email;
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
}
