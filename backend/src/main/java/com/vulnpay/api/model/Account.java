package com.vulnpay.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity 
@Table(name="accounts")
public class Account {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @Column(nullable = false,unique = true,length = 100)
    private String upiId;

    @Column(nullable = false,unique = true,length = 50)
    private String accountNumber;

    @Column(nullable = false,precision = 15,scale = 2)
    private BigDecimal balance;

    public Account(){
    }

    public Account(User user,String accountNumber,BigDecimal balance,String upiId){
        this.accountNumber=accountNumber;
        this.balance=balance;
        this.upiId=upiId;
        this.user=user;
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id=id;
    }

    public User getUser(){
        return user;
    }
    public void setUser(User user){
        this.user=user;
    }

    public String getUpiId(){
        return upiId;
    }
    public void setUpiId(String upiId){
        this.upiId=upiId;
    }

    public String getAccountNumber(){
        return accountNumber;
    }
    public void setAccountNumber(String accountNumber){
        this.accountNumber=accountNumber;
    }

    public BigDecimal getBalance(){
        return balance;
    }
    public void setBalance(BigDecimal balance){
        this.balance=balance;
    }
}
