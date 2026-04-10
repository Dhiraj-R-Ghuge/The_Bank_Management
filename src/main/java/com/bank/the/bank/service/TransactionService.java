package com.bank.the.bank.service;

import com.bank.the.bank.dto.TransactionDTO;
import com.bank.the.bank.entity.Transaction;

public interface TransactionService {
    void saveTransaction(TransactionDTO transactionDTO);

}
