package com.bank.the.bank.utils;

import java.time.Year;

public class AccountUtils {
    public  static final String    ACCOUNT_EXISTS_CODE="001";
    public  static final String    ACCOUNT_EXISTS_MESSAGE="This user already exists  has an account created: ";
    public  static final String    ACCOUNT_CREATION_SUCCESS="002";
    public  static final String    ACCOUNT_CREATION_MESSAGE="Account has been Successfully  created ";
    public  static final String    ACCOUNT_NOT_EXISTS_CODE="003";
    public  static final String    ACCOUNT_NOT_EXISTS_MESSAGE="User with proivded Account Number does not exist ";
    public  static final String    ACCOUNT_FOUND_CODE="004";
    public  static final String    ACCOUNT_FOUND_SUCCESS="User Account Found ";
    public  static final String    ACCOUNT_CREDITED_SUCCESS="005";
    public  static final String    ACCOUNT_CREDITED_SUCCESS_MESSAGE="User Account was credited successfully";
    public  static final String    INSUFFICIENT_BALANCE_CODE="006";
    public  static final String    INSUFFICIENT_BALANCE_MESSAGE="Insufficient Balance";

    public  static final String    ACCOUNT_DEBITED_SUCCESS="007";
    public  static final String    ACCOUNT_DEBITED_SUCCESS_MESSAGE="Account has been successfully debited ";
    public static final String     TRANSFER_SUCCESSFUL_CODE="008 ";
    public static final String     TRANSFER_SUCCESSFUL_MESSAGE="Transfer  successful ";
    public static  String generateAccountNumber(){
        /**
         * 2023 + randomsixdigits
         */
        Year CurrentYear = Year.now();
        int min=100000;
        int max=999999;

        //generate a ranodom number between min and max

        int randnumber=(int)Math.floor(Math.random()*(max-min+1)+min);

        //convert the current and randomNumber to strings, then  concatenate them

        String year=String.valueOf(CurrentYear);
        String  randomnumber=String.valueOf(randnumber);
        StringBuilder accountnumber=new StringBuilder();
        return accountnumber.append(year).append(randomnumber).toString();
    }

}