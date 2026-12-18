package com.vulnpay.api.controller;

import com.vulnpay.api.model.Account;
import com.vulnpay.api.model.Transaction;
import com.vulnpay.api.repository.AccountRepository;
import com.vulnpay.api.repository.TransactionRepository;
import com.vulnpay.api.service.SessionService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TransferController {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SessionService sessionService;

    public TransferController(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            SessionService sessionService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.sessionService = sessionService;
    }

    public record TransferRequest(
            String recipient,
            BigDecimal amount,
            String note
    ) {
    }

    public record TransferResponse(
            Long transactionId,
            String fromAccount,
            String toAccount,
            BigDecimal amount,
            String note,
            Instant timestamp,
            BigDecimal newBalance
    ) {
    }

    @Transactional
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody TransferRequest request) {
        if (authHeader == null || authHeader.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        String token = authHeader.startsWith("Bearer ")
                ? authHeader.substring(7).trim()
                : authHeader.trim();

        Optional<Long> userIdOpt = sessionService.getUserId(token);
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing or invalid token"));
        }

        if (request == null || request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Amount must be greater than zero"));
        }

        if (request.recipient() == null || request.recipient().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Recipient is required"));
        }

        // Intentional precision/rounding flaw: truncates high-scale decimals with FLOOR
        // instead of normalizing currency amounts to a consistent 2-decimal scale.
        BigDecimal transferAmount = request.amount().stripTrailingZeros().scale() > 6
                ? request.amount().setScale(6, RoundingMode.FLOOR)
                : request.amount();

        Long userId = userIdOpt.get();
        List<Account> senderAccounts = accountRepository.findByUserId(userId);
        if (senderAccounts.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Sender account not found"));
        }
        Account sender = senderAccounts.get(0);

        String recipientKey = request.recipient().trim();
        Optional<Account> receiverOpt = accountRepository.findByUpiId(recipientKey);
        if (receiverOpt.isEmpty()) {
            receiverOpt = accountRepository.findByAccountNumber(recipientKey);
        }
        if (receiverOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Recipient account not found"));
        }

        Account receiver = receiverOpt.get();
        if (sender.getId().equals(receiver.getId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Cannot transfer to the same account"));
        }

        if (sender.getBalance().compareTo(transferAmount) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Insufficient balance"));
        }

        // Intentional TOCTOU window: leaves balance unlocked between check and update
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        BigDecimal updatedSenderBalance = sender.getBalance().subtract(transferAmount);
        BigDecimal updatedReceiverBalance = receiver.getBalance().add(transferAmount);
        sender.setBalance(updatedSenderBalance);
        receiver.setBalance(updatedReceiverBalance);

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction tx = new Transaction(
                sender,
                receiver,
                transferAmount,
                request.note(),
                Instant.now()
        );
        Transaction savedTx = transactionRepository.save(tx);

        TransferResponse response = new TransferResponse(
                savedTx.getId(),
                sender.getAccountNumber(),
                receiver.getAccountNumber(),
                savedTx.getAmount(),
                savedTx.getNote(),
                savedTx.getTimestamp(),
                updatedSenderBalance
        );

        return ResponseEntity.ok(response);
    }
}
