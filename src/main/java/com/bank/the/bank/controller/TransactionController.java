package com.bank.the.bank.controller;

import com.bank.the.bank.entity.Transaction;
import com.bank.the.bank.service.BankStatement;
import com.itextpdf.text.DocumentException;
import org.springframework.web.bind.annotation.*;

import java.io.FileNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/bankStatement")
public class TransactionController {
    private  final  BankStatement bankStatement;

    public TransactionController(BankStatement bankStatement) {
        this.bankStatement = bankStatement;
    }
    @GetMapping
    public List<Transaction> generateBankStatement(@RequestParam String accountNumber,@RequestParam String startDate,@RequestParam String endDate) throws DocumentException, FileNotFoundException {

        return  bankStatement.generateStatement(accountNumber,startDate,endDate);
    }

}
