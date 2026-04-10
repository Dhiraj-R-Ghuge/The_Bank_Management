package com.bank.the.bank.service;

import com.bank.the.bank.dto.TransactionDTO;
import com.bank.the.bank.entity.Transaction;
import com.bank.the.bank.repository.TransactionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TransactionServiceImpl implements TransactionService{
    @Autowired
    TransactionRepo transactionRepo;
    @Override
    public void saveTransaction(TransactionDTO transactionDTO) {
        Transaction transaction=Transaction.builder()
                .transactionType(transactionDTO.getTransactionType())
                .accountNumber(transactionDTO.getAccountNumber())
                .amount(transactionDTO.getAmount())
                .status("Success")
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
        transactionRepo.save(transaction);
        System.out.println("Transaction Saved Successfully");



    }
}
