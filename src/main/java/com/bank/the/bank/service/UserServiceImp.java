package com.bank.the.bank.service;

import com.bank.the.bank.config.JwtTokenProvider;
import com.bank.the.bank.config.SecurityConfig;
import com.bank.the.bank.dto.*;
import com.bank.the.bank.entity.Role;
import com.bank.the.bank.entity.Transaction;
import com.bank.the.bank.entity.User;
import com.bank.the.bank.repository.UserRepository;
import com.bank.the.bank.utils.AccountUtils;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

@Service

public class UserServiceImp implements  UserService {
    @Autowired
    UserRepository userRepository;
    @Autowired
    EmailService emailService;

    @Autowired
    TransactionService transactionService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Override
    public BankResponse createAccount(UserRequest userRequest) {
        /**
         * creating an account - saving a new user  into the db
         *Check if user alerady exist or an account
         */
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();


        }
        User newUser = User.builder()
                .firstname(userRequest.getFirstname())
                .lastname(userRequest.getLastname())
                .othername(userRequest.getOthername())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .stateOfOrigin(userRequest.getStateOfOrigin())
                .accountNumber(AccountUtils.generateAccountNumber())
                .accountBalance(BigDecimal.ZERO)
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .phoneNumber(userRequest.getPhoneNumber())
                .alternativephoneNumber(userRequest.getAlternativephoneNumber())
                .status("ACTIVE")
                .role(Role.valueOf("ROLE_ADMIN"))
                .build();

        User savedUser = userRepository.save(newUser);
        //send rmail alert
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congrulations Your Account Has been Successfully Created. \n Your Account Details:   " +
                        "Account Name:  " + savedUser.getFirstname() + " " + savedUser.getOthername() + "\nAccount Number: " + savedUser.getAccountNumber())

                .build();
        emailService.sendEmailAlert(emailDetails);

        //
        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREATION_SUCCESS)
                .responseMessage((AccountUtils.ACCOUNT_CREATION_MESSAGE))
                .accountInfo(AccountInfo.builder()
                        .accountBalance(savedUser.getAccountBalance())
                        .accountNumber(savedUser.getAccountNumber())
                        .accountname(savedUser.getFirstname() + " " + savedUser.getLastname() + " " + savedUser.getOthername())


                        .build())
                .build();

    }
public  BankResponse login(LoginDto loginDto){
    Authentication authentication=null;
    authentication=authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginDto.getEmail(),loginDto.getPassword())
    );

    EmailDetails loginAlert=EmailDetails.builder()
            .subject("Yor' re logged in!")
            .recipient(loginDto.getEmail())
            .messageBody("You logged into your account. If you did not ")

            .build();
    emailService.sendEmailAlert(loginAlert);
    return  BankResponse.builder()
            .responseCode("Login Succes")
            .responseMessage(jwtTokenProvider.generateToken(authentication))
            .build();

}
    @Override
    public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
        //check if the provided account number in exists in the db
        boolean isAccountExist = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
        if (!isAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_FOUND_CODE)
                .responseMessage(AccountUtils.ACCOUNT_FOUND_SUCCESS)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundUser.getAccountBalance())
                        .accountNumber(foundUser.getAccountNumber())
                        .accountname(foundUser.getFirstname() + " " + foundUser.getLastname() + " " + foundUser.getOthername())
                        .build())

                .build();
    }

    @Override
    public String nameEnquiry(EnquiryRequest request) {
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if (!isAccountExist) {
            return AccountUtils.ACCOUNT_NOT_EXISTS_MESSAGE;
        }
        User foundUser = userRepository.findByAccountNumber(request.getAccountNumber());
        return foundUser.getFirstname() + " " + foundUser.getLastname() + " " + foundUser.getOthername();
    }
    //balance enquiry, name enquiry,credit the account ,debit the account, transfer


    //user data fetching entity is done,repo is done right now
    //write a buisness logic
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public BankResponse creditAccount(CreditDebitRequest request) {
        //checking if the account exist
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if (!isAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();


        }
        User userToCredit = userRepository.findByAccountNumber(request.getAccountNumber());
        userToCredit.setAccountBalance(userToCredit.getAccountBalance().add(request.getAmount()));
        userRepository.save(userToCredit);

        //save transaction
        TransactionDTO transactionDTO= TransactionDTO.builder()
                .accountNumber(userToCredit.getAccountNumber())
                .transactionType("CREDIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDTO);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS)
                .responseMessage(AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountname(userToCredit.getFirstname() + " " + userToCredit.getLastname() + " " + userToCredit.getOthername())
                        .accountBalance(userToCredit.getAccountBalance())
                        .accountNumber(request.getAccountNumber())


                        .build())

                .build();
    }

    @Override
    public BankResponse debitAccount(CreditDebitRequest request) {
        //check if account exist
        // checj if the amount  you intend to withdraw is not more than  the current account balance
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if (!isAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();

        }

        User userToDebit = userRepository.findByAccountNumber(request.getAccountNumber());
        BigInteger availableBalance =userToDebit.getAccountBalance().toBigInteger();
        BigInteger debitAmount = request.getAmount().toBigInteger();
        if (availableBalance.intValue() < debitAmount.intValue()) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        }



        else {
            userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(request.getAmount()));
            userRepository.save(userToDebit);
            TransactionDTO transactionDTO= TransactionDTO.builder()
                    .accountNumber(userToDebit.getAccountNumber())
                    .transactionType("DEBIT")
                    .amount(request.getAmount())
                    .build();

            transactionService.saveTransaction(transactionDTO);
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS)
                    .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                    .accountInfo(AccountInfo.builder()
                            .accountNumber(request.getAccountNumber())
                            .accountname(userToDebit.getFirstname() + " " + userToDebit.getLastname() + " " + userToDebit.getOthername())
                            .accountBalance(userToDebit.getAccountBalance())
                            .build())


                    .build();
        }

    }
            //transer service logic implementation
    @Override
    public BankResponse transfer(TransferRequest request) {
        //get the account to debit(check if it  exists)
        //check if the amount  debiting  is not more than the current balance
        //debit the  account
        //get the account to credit
        //credit the account
       // boolean isSourceAccountExist=userRepository.existsByAccountNumber(request.getSourceAccountNumber());
        boolean isDestinationAccountExist=userRepository.existsByAccountNumber(request.getDestinationaccountNumber());
        if(!isDestinationAccountExist){

            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();

        }
        User sourceAccountUser=userRepository.findByAccountNumber(request.getSourceAccountNumber());
        if(request.getAmount().compareTo(sourceAccountUser.getAccountBalance())>0){
            return  BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)

                    .build();
        }
        sourceAccountUser.setAccountBalance(sourceAccountUser.getAccountBalance().subtract(request.getAmount()));
        String sourceUsername=sourceAccountUser.getFirstname()+" "+ sourceAccountUser.getLastname()+" "+sourceAccountUser.getOthername();

        userRepository.save(sourceAccountUser);
        EmailDetails debitAlert= EmailDetails.builder()
                .subject("Debit Alert")
                .recipient(sourceAccountUser.getEmail())
                .messageBody("the Sum of "+request.getAmount()+"has been deducted from your amount ! your current balance is  "+sourceAccountUser.getAccountBalance())
                .build();

        emailService.sendEmailAlert(debitAlert);


        User destinationAccountUser=userRepository.findByAccountNumber(request.getDestinationaccountNumber());
        destinationAccountUser.setAccountBalance(destinationAccountUser.getAccountBalance().add(request.getAmount()));
        String recipientUsername=destinationAccountUser.getFirstname() +" "+destinationAccountUser.getLastname()+" "+destinationAccountUser.getOthername();
        userRepository.save(destinationAccountUser);
        EmailDetails creditalert= EmailDetails.builder()
                .subject("Credit Alert")
                .recipient(destinationAccountUser.getEmail())
                .messageBody("the  "+request.getAmount()+"has been  sent to  from your account "+sourceUsername+ " your current balance is  "+sourceAccountUser.getAccountBalance())
                .build();

        emailService.sendEmailAlert(creditalert );
        TransactionDTO transactionDTO= TransactionDTO.builder()
                .accountNumber(destinationAccountUser.getAccountNumber())
                .transactionType("CREDIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDTO);


        return BankResponse.builder()
                .responseCode(AccountUtils.TRANSFER_SUCCESSFUL_CODE)
                .responseMessage(AccountUtils.TRANSFER_SUCCESSFUL_MESSAGE)
                .accountInfo(null)
                .build();

    }

    @Override
    public BankResponse updateUser(Long id, UserRequest userRequest) {
        // 1. Find user by ID
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Update fields
        user.setFirstname(userRequest.getFirstname());
        user.setLastname(userRequest.getLastname());
        user.setOthername(userRequest.getOthername());
        user.setGender(userRequest.getGender());
        user.setAddress(userRequest.getAddress());
        user.setStateOfOrigin(userRequest.getStateOfOrigin());
        user.setEmail(userRequest.getEmail());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        user.setAlternativephoneNumber(userRequest.getAlternativephoneNumber());

        // 3. Save updated user
        userRepository.save(user);

        // 4. Return response
        return BankResponse.builder()
                .responseCode("00")
                .responseMessage("User updated successfully")
                .accountInfo(null)
                .build();
    }




}
