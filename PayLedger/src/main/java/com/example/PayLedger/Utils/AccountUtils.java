package com.example.PayLedger.Utils;


import java.time.Year;

public class AccountUtils {

    public static final String ACCOUNT_EXISTS_CODE = "001";
    public static final String ACCOUNT_EXISTS_MESSAGE = "This user already exists with account";


    public static final String ACCOUNT_CREATION_SUCCESS_CODE = "002";
    public static final String ACCOUNT_CREATION_MESSAGE = "Account is successfully created!!";

    public static final String ACCOUNT_DOESNOT_EXISTS_CODE = "003";
    public static final String ACCOUNT_DOESNOT_EXISTS_MESSAGE = "User with account Number doesn't exists";

    public static final String ACCOUNT_FOUND_CODE = "004";
    public static final String ACCOUNT_FOUND_MESSAGE = "User account found";

    public static final String ACCOUNT_CREDITED_SUCCESS_CODE = "005";
    public static final String ACCOUNT_CREDITED_MESSAGE = "User Account successfully credited!!";

    public static final String ACCOUNT_INSUFFICIENT_BALANCE_CODE= "006";
    public static final String ACCOUNT_INSUFFICIENT_BALANCE_MESSAGE = "User Account has insufficient amount";

    public static final String ACCOUNT_DEBIT_CODE = "007";
    public static final String ACCOUNT_DEBITED_MESSAGE = "User Account successfully debited!!";
    public static final String ACCOUNT_TRANSFER_CODE = "008";
    public static final String ACCOUNT_TRAN_MESSAGE = "transfer successful!!";


    public static String generateAccountNumber() {
        Year currentYear = Year.now();
        int min = 100000;
        int max = 999999;


        // to generate random number
        int randNumber = (int) Math.floor(Math.random() * (max - min + 1) + min);

        // convert int to string
        String year = String.valueOf(currentYear);
        String randomNumber = String.valueOf(randNumber);
        StringBuilder accountNumber = new StringBuilder();

        return accountNumber.append(year).append(randomNumber).toString();


    }
}
