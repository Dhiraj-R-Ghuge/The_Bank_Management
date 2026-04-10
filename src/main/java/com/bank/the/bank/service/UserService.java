package com.bank.the.bank.service;

import com.bank.the.bank.dto.*;
import com.bank.the.bank.entity.User;

import java.util.List;

public interface UserService {
    BankResponse createAccount(UserRequest userRequest);

    BankResponse balanceEnquiry(EnquiryRequest enquiryRequest);

    String nameEnquiry(EnquiryRequest request);
    List<User> getAllUsers();
    BankResponse creditAccount(CreditDebitRequest request);
    BankResponse debitAccount(CreditDebitRequest request);

    BankResponse transfer(TransferRequest request);
    BankResponse updateUser(Long id, UserRequest userRequest);
    BankResponse login(LoginDto loginDto);
}