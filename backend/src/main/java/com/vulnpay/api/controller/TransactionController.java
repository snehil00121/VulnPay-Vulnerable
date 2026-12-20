package com.vulnpay.api.controller;

import com.vulnpay.api.model.Account;
import com.vulnpay.api.model.Transaction;
import com.vulnpay.api.repository.AccountRepository;
import com.vulnpay.api.repository.TransactionRepository;
import com.vulnpay.api.service.SessionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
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
public class TransactionController {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SessionService sessionService;

    public TransactionController(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            SessionService sessionService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.sessionService = sessionService;
    }

    public record TransactionResponse(
            Long id,
            String fromAccount,
            String toAccount,
            BigDecimal amount,
            String note,
            Instant timestamp
    ) {
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> transactions(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Optional<Long> userIdOpt = resolveUserId(authHeader);
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        List<Account> accounts = accountRepository.findByUserId(userIdOpt.get());
        Map<Long, Transaction> uniqueTx = new LinkedHashMap<>();

        for (Account account : accounts) {
            for (Transaction tx : transactionRepository.findBySenderAccount_Id(account.getId())) {
                uniqueTx.putIfAbsent(tx.getId(), tx);
            }
            for (Transaction tx : transactionRepository.findByReceiverAccount_Id(account.getId())) {
                uniqueTx.putIfAbsent(tx.getId(), tx);
            }
        }

        List<TransactionResponse> response = uniqueTx.values().stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions/{id}")
    public ResponseEntity<?> transactionById(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {
        Optional<Long> userIdOpt = resolveUserId(authHeader);
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        Optional<Transaction> txOpt = transactionRepository.findById(id);
        if (txOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Transaction not found"));
        }

        // Intentional BOLA/IDOR: returns any transaction by ID without checking
        // whether userIdOpt.get() owns senderAccount or receiverAccount.
        return ResponseEntity.ok(toResponse(txOpt.get()));
    }

    private TransactionResponse toResponse(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getSenderAccount().getAccountNumber(),
                tx.getReceiverAccount().getAccountNumber(),
                tx.getAmount(),
                tx.getNote(),
                tx.getTimestamp()
        );
    }

    private Optional<Long> resolveUserId(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return Optional.empty();
        }
        String token = authHeader.startsWith("Bearer ")
                ? authHeader.substring(7).trim()
                : authHeader.trim();
        return sessionService.getUserId(token);
    }
}
