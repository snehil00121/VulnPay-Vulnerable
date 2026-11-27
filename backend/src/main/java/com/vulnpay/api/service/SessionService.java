package com.vulnpay.api.service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service 
public class SessionService{
    private final ConcurrentHashMap<String, Long> sessions=new ConcurrentHashMap<>();

    public String createSession(Long userId){
        String token=UUID.randomUUID().toString();
        sessions.put(token,userId);
        return token;
    }

    public Optional<Long> getUserId(String token){
        if(token==null || token.isBlank()){
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(token));
    }
}