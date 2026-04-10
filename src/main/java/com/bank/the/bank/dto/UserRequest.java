package com.bank.the.bank.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
    private String  firstname;

    private String  lastname;
    private String  othername;
    private String  gender;
    private String address;
    private  String stateOfOrigin;

    private String email;
    private String password;
   // @Pattern(regexp = "\\d{10}", message = "Phone number must be 10 digits")
    private  String phoneNumber;
    private  String alternativephoneNumber;

}
