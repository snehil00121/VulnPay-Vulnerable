package com.vulnpay.api.repository;

import com.vulnpay.api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface TransactionRepository extends JpaRepository<Transaction,Long>{
    Optional<Transaction> findById(Long id);
    List<Transaction> findBySenderAccount_Id(Long senderAccount_Id);
    List<Transaction> findByReceiverAccount_Id(Long receiverAccount_Id);
}
