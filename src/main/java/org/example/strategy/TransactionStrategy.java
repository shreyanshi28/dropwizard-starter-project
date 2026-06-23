package org.example.strategy;

import org.example.models.dto.TransactionContext;

/**
 * Encapsulates the execution logic for a specific transaction type.
 *
 * <p>Implementations must be stateless and thread-safe.
 * Each implementation handles one transaction type and only one.
 */
public interface TransactionStrategy {

    void execute(TransactionContext context);
}

