package com.vulnpay.app.dto;

import java.math.BigDecimal;

public class AccountResponse {
    private Long id;
    private String accountNumber;
    private String upiId;
    private BigDecimal balance;

    public AccountResponse(){
    }

    public AccountResponse(Long id,String accountNumber,String upiId,BigDecimal balance){
        this.id=id;
        this.accountNumber=accountNumber;
        this.upiId=upiId;
        this.balance=balance;
    }

    public Long getId(){
        return this.id;
    }
    public void setId(Long id){
        this.id=id;
    }

    public String getAccountNumber(){
        return this.accountNumber;
    }
    public void setAccountNumber(String accountNumber){
        this.accountNumber=accountNumber;
    }

    public String getUpiId(){
        return this.upiId;
    }
    public void setUpiId(String upiId){
        this.upiId=upiId;
    }

    public BigDecimal getBalance(){
        return this.balance;
    }
    public void setBalance(BigDecimal balance){
        this.balance=balance;
    }

}
