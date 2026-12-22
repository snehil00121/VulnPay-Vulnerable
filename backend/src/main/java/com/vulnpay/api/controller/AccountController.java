package com.vulnpay.api.controller;

import com.vulnpay.api.model.Account;
import com.vulnpay.api.repository.AccountRepository;
import com.vulnpay.api.service.SessionService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final AccountRepository accountRepository;
    private final SessionService sessionService;

    public AccountController(AccountRepository accountRepository, SessionService sessionService) {
        this.accountRepository = accountRepository;
        this.sessionService = sessionService;
    }

    public record AccountResponse(
        Long id,
        String accountNumber,
        String upiId,
        BigDecimal balance
    ) {
    }

    @GetMapping("/accounts")
    public ResponseEntity<?> getMethodName(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing or Invalid Token"));
        }

        String token = authHeader.startsWith("Bearer ")
                ? authHeader.substring(7).trim()
                : authHeader.trim();

        Optional<Long> userIdOpt = sessionService.getUserId(token);
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        List<Account> accounts = accountRepository.findByUserId(userIdOpt.get());
        List<AccountResponse> response = accounts.stream()
            .map(acc -> new AccountResponse(
                acc.getId(),
                acc.getAccountNumber(),
                acc.getUpiId(),
                acc.getBalance()
            ))
            .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<?> getAccountById(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {
        if (authHeader == null || authHeader.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing or Invalid Token"));
        }

        String token = authHeader.startsWith("Bearer ")
                ? authHeader.substring(7).trim()
                : authHeader.trim();

        Optional<Long> userIdOpt = sessionService.getUserId(token);
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        // Intentional BOLA/IDOR: returns any account record without checking owner userId.
        Optional<Account> accountOpt = accountRepository.findById(id);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Account not found"));
        }

        Account acc = accountOpt.get();
        return ResponseEntity.ok(new AccountResponse(
                acc.getId(),
                acc.getAccountNumber(),
                acc.getUpiId(),
                acc.getBalance()
        ));
    }
}
