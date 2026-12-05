package com.vulnpay.app.dto;

import java.math.BigDecimal;

public class TransferResponse {
    private Long transactionId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String note;
    private String timestamp;
    private BigDecimal newBalance;

    public TransferResponse(){
    }

    public TransferResponse(Long transactionId,String fromAccount,String toAccount,BigDecimal amount,String note,String timestamp,BigDecimal newBalance){
        this.transactionId=transactionId;
        this.fromAccount=fromAccount;
        this.toAccount=toAccount;
        this.amount=amount;
        this.note=note;
        this.timestamp=timestamp;
        this.newBalance=newBalance;
    }

    public Long getTransactionId(){
        return this.transactionId;
    }
    public void setTransactionId(Long transactionId){
        this.transactionId = transactionId;
    }

    public String getFromAccount(){
        return this.fromAccount;
    }
    public void setFromAccount(String fromAccount){
        this.fromAccount = fromAccount;
    }

    public toAccount getToAccount(){
        return this.toAccount;
    }
    public void setToAccount(String toAccount){
        this.toAccount = toAccount;
    }

    public BigDecimal getAmount(){
        return this.amount;
    }
    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }

    public String getNote(){
        return this.note;
    }
    public void setNote(String note){
        this.note = note;
    }

    public String getTimestamp(){
        return this.timestamp;
    }
    public void setTimestamp(String timestamp){
        this.timestamp = timestamp;
    }

    public BigDecimal getNewBalance(){
        return this.newBalance;
    }
    public void setNewBalance(BigDecimal newBalance){
        this.newBalance = newBalance;
    }
}
