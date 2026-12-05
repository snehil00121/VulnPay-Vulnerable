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

    public String getToken(){
        return this.token;
    }
    public void setToken(String token){
        this.token = token;
    }

    public String getUsername(){
        return this.username;
    }
    public void setUsername(String username){
        this.username = username;
    }

    public Long getUserId(){
        return this.userId;
    }
    public void setUserId(Long userId){
        this.userId=userId;
    }

}
