package com.bank.the.bank.service;

import com.bank.the.bank.dto.EmailDetails;
import com.bank.the.bank.entity.Transaction;
import com.bank.the.bank.entity.User;
import com.bank.the.bank.repository.TransactionRepo;
import com.bank.the.bank.repository.UserRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;



@Service
@Slf4j
@AllArgsConstructor

public class BankStatement {

    //private static final Logger log = LoggerFactory.getLogger(BankStatement.class);
    private TransactionRepo transactionRepo;
    private UserRepository userRepository;
    private EmailService emailService;

    private static final String FILE="C:\\Users\\dhira\\Documents\\MyStatemen.pdf";
    /**
     * retrive list of trasnsactions within a  date range  given an account number
     * generate a pdf file of transactions
     * send file via mail
     */
    public List<Transaction> generateStatement(String accountNumber,String startDate, String endDate) throws FileNotFoundException, DocumentException {
        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);
        List<Transaction> transactionList = transactionRepo.findAll().stream().filter(transaction -> transaction.getAccountNumber().equals(accountNumber))
                .filter(transaction -> transaction.getCreatedAt() != null)
                .filter(transaction -> transaction.getCreatedAt().toLocalDate().isEqual(start)).filter(transaction -> transaction.getCreatedAt().toLocalDate().isEqual(end)).toList();
        User user=userRepository.findByAccountNumber(accountNumber);
        String customerName=user.getFirstname()+" "+ user.getLastname()+" "+user.getOthername();
        Rectangle statementsize = PageSize.A4;
        Document document = new Document(statementsize);
        log.info("setting size of document");
        OutputStream outputStream = new FileOutputStream(FILE);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        PdfPTable bankInfo = new PdfPTable(1);
        PdfPCell bankName = new PdfPCell(new Phrase("The Java Bank"));
        bankName.setBorder(0);
        bankName.setBackgroundColor(BaseColor.BLUE);
        bankName.setPadding(20f);

        PdfPCell bankAddress = new PdfPCell(new Phrase("101 ,tower b diwar complex ,dhule road ,nandurbar, maharashtra"));
        bankAddress.setBorder(0);
        bankInfo.addCell(bankName);
        bankInfo.addCell(bankAddress);

        PdfPTable statementInfo = new PdfPTable(2);
        PdfPCell customerInfo = new PdfPCell(new Phrase("Start Date:" + startDate));
        customerInfo.setBorder(0);
        PdfPCell statement=new PdfPCell(new Phrase("STATEMENT OF ACCOUNT"));
        statement.setBorder(0);
        PdfPCell stopDate=new PdfPCell(new Phrase("End Date"+endDate));
        stopDate.setBorder(0);


        PdfPCell name=new PdfPCell(new Phrase("Customer Name : "+customerName));
        name.setBorder(0);
        PdfPCell space=new PdfPCell();
        PdfPCell address=new PdfPCell(new Phrase("Customer Address"+ user.getAddress()));
        address.setBorder(0);

        PdfPTable transaction=new PdfPTable(4);
        PdfPCell date=new PdfPCell(new Phrase("Date"));
        date.setBackgroundColor(BaseColor.BLUE);
        date.setBorder(0);
        PdfPCell transactionType=new PdfPCell(new Phrase("Transaction Type"));
        transactionType.setBackgroundColor(BaseColor.BLUE);
        transactionType.setBorder(0);
        PdfPCell transactionamount=new PdfPCell(new Phrase("Transaction Amount"));
        transactionamount.setBackgroundColor(BaseColor.BLUE);
        transactionamount.setBorder(0);

        PdfPCell status=new PdfPCell(new Phrase("STATUS"));
        status.setBackgroundColor(BaseColor.BLUE);
        status.setBorder(0);

        transaction.addCell(date);
        transaction.addCell(transactionType);
        transaction.addCell(transactionamount);
        transaction.addCell(status);

        transactionList.forEach(transaction1 -> {
            transaction.addCell(new Phrase(transaction1.getCreatedAt().toString()));
            transaction.addCell(new Phrase(transaction1.getTransactionType()));
            transaction.addCell(new Phrase(transaction1.getAmount().toString()));
            transaction.addCell(new Phrase(transaction1.getStatus()));
        });

        statementInfo.addCell(customerInfo);
        statementInfo.addCell(statement);
        statementInfo.addCell(endDate);
        statementInfo.addCell(customerName);
        statementInfo.addCell(space);
        statementInfo.addCell(address);

        document.add(bankInfo);
        document.add(statementInfo);
        document.add(transaction);

        document.close();

        EmailDetails emailDetails= EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Statement of account")
                .messageBody("Kindly find your requested account statement attached")
                .attachment(FILE)
                .build();

        emailService.sendemailAttachment(emailDetails);












        return transactionList;

    }
}
