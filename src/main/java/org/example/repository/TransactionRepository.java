package org.example.repository;

import org.example.entity.Transaction;
import org.example.models.enums.TransactionState;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Optional<Transaction> findById(String transactionId);

    Optional<Transaction> findByRequestId(String requestId);

    /**
     * Used by retry processor, reconciliation job and dead-letter-queue handlers.
     */
    List<Transaction> findByStatus(TransactionState status);

    void save(Transaction transaction);

    void update(Transaction transaction);
}

