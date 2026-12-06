package com.vulnpay.app.dto;

import java.math.BigDecimal;

public class TransactionResponse {
    private Long id;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String note;
    private String timestamp;

    public TransactionResponse(){
    }

    public TransactionResponse(Long id,String fromAccount,String toAccount,BigDecimal amount,String note,String timestamp){
        this.id=id;
        this.fromAccount=fromAccount;
        this.toAccount=toAccount;
        this.amount=amount;
        this.note=note;
        this.timestamp=timestamp;
    }

    public Long getId(){
        return this.id;
    }
    public void setId(Long id){
        this.id=id;
    }

    public String getFromAccount(){
        return this.fromAccount;
    }
    public void setFromAccount(String fromAccount){
        this.fromAccount=fromAccount;
    }

    public String getToAccount(){
        return this.toAccount;
    }
    public void setToAccount(String toAccount){
        this.toAccount=toAccount;
    }

    public BigDecimal getAmount(){
        return this.amount;
    }
    public void setAmount(BigDecimal amount){
        this.amount=amount;
    }

    public String getNote(){
        return this.note;
    }
    public void setNote(String note){
        this.note=note;
    }

    public String getTimestamp(){
        return this.timestamp;
    }
    public void setTimestamp(String timestamp){
        this.timestamp=timestamp;
    }
}
