package com.vulnpay.api.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private record SessionEntry(Long userId, Instant createdAt) {
    }

    private final ConcurrentHashMap<String, SessionEntry> sessions = new ConcurrentHashMap<>();

    public String createSession(Long userId) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new SessionEntry(userId, Instant.now()));
        return token;
    }

    public Optional<Long> getUserId(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        SessionEntry entry = sessions.get(token);
        return entry != null ? Optional.of(entry.userId()) : Optional.empty();
    }
}
