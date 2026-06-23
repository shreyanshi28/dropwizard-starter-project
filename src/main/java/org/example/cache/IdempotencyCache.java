package org.example.cache;

import java.util.Optional;

/**
 * Contract for idempotency storage.
 * Maps requestId → transactionId so that duplicate API calls
 * return the same result without reprocessing.
 */
public interface IdempotencyCache {

    /**
     * Returns the transactionId previously stored for the given requestId,
     * or an empty Optional if not present.
     */
    Optional<String> getTransactionId(String requestId);

    /**
     * Stores the mapping requestId → transactionId.
     */
    void put(String requestId, String transactionId);
}

