package com.bank.the.bank.controller;

import com.bank.the.bank.dto.*;
import com.bank.the.bank.entity.User;
import com.bank.the.bank.service.BankStatement;
import com.bank.the.bank.service.UserService;
import com.bank.the.bank.service.UserServiceImp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@Tag(name="User Account Management APIs")
public class UserController {
    @Autowired
    UserService userService;
    @Operation(
            summary="Create New User Account",
            description = "Creating a new user and assining an account ID"

    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 CREATED"
    )

    @PostMapping
    public BankResponse createAccount(@RequestBody UserRequest userRequest){
        return userService.createAccount(userRequest);
    }
    @Operation(
            summary="Balance Enquiry",
            description = "Given an account number, check how much the user has"

    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 SUCCESS"
    )

    @GetMapping("balanceEnquiry")
    public BankResponse balanceEnquiry(@RequestBody EnquiryRequest request){
        return  userService.balanceEnquiry(request);
    }

    @GetMapping("nameEnquiry")
    public String nameEnquiry(@RequestBody EnquiryRequest request){
        return  userService.nameEnquiry(request);
    }

    //API to fecth users
    @GetMapping("/users")
    public List<User> getUsers(){
        return  userService.getAllUsers();
    }

    @PostMapping("credit")
    public BankResponse creditAccount(@RequestBody CreditDebitRequest request){
        return userService.creditAccount(request);
    }
    @PutMapping("/update/{id}")
    public BankResponse updateUser(
            @PathVariable Long id,
            @RequestBody UserRequest userRequest) {
        return userService.updateUser(id, userRequest);
    }


    @PostMapping("debit")
    public BankResponse debitAccount(@RequestBody CreditDebitRequest request){
        return userService.debitAccount(request);
    }
    @PostMapping("transfer")
    public BankResponse transfer(@RequestBody TransferRequest request){
        return userService.transfer(request);
    }
    @PostMapping("/login")
    public  BankResponse login(@RequestBody LoginDto loginDto){
        return userService.login(loginDto );
    }

}
