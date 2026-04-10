package com.bank.the.bank.service;

import com.bank.the.bank.dto.EmailDetails;

public interface EmailService {
    void sendEmailAlert(EmailDetails emailDetails);
    void sendemailAttachment(EmailDetails emailDetails);

}
