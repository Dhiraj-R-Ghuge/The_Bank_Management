package com.bank.the.bank.repository;

import com.bank.the.bank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepo  extends JpaRepository<Transaction ,String> {


}
