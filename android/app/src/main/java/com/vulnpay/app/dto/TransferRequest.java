package com.vulnpay.app.dto;
import java.math.BigDecimal;

public class TransferRequest {
    private String recipient;
    private BigDecimal amount;
    private String note;

    public TransferRequest(){
    }

    public TransferRequest(String recipient,BigDecimal amount,String note){
        this.recipient=recipient;
        this.amount=amount;
        this.note=note;
    }

    public String getRecipient(){
        return this.recipient;
    }
    public void setRecipient(String recipient){
        this.recipient=recipient;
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
}
