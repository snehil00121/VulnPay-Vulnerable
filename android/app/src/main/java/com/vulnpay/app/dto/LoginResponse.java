package com.vulnpay.app.dto;

public class LoginResponse {
    private String token;
    private String username;
    private Long userId;

    public LoginResponse(){
    }

    public LoginResponse(String token,String username,Long userId){
        this.token=token;
        this.username=username;
        this.userId=userId;
    }

    public getToken(){
    }

    public getToken(String token){
        return token;
    }

    public getUsername(){
    }

    public getUsername(username){
        return username;
    }

    public getUserId(){
    }

    public getUserId(userId){
        return userId;
    }
}
