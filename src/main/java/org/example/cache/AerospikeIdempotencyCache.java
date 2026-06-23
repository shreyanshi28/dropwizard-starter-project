package org.example.cache;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.storage.AerospikeCommands;
import org.example.storage.AerospikeSet;

import java.util.Optional;

/**
 * Aerospike-backed idempotency cache.
 *
 * <p>Stores requestId → transactionId with a configurable TTL defined in config.yml
 * under the {@code IDEMPOTENCY_CACHE} set.
 *
 * <p>Account balances are intentionally NOT cached here; only the requestId mapping
 * is stored to satisfy idempotency requirements.
 */
@Singleton
public class AerospikeIdempotencyCache implements IdempotencyCache {

    private final AerospikeCommands aerospikeCommands;

    @Inject
    public AerospikeIdempotencyCache(AerospikeCommands aerospikeCommands) {
        this.aerospikeCommands = aerospikeCommands;
    }

    @Override
    public Optional<String> getTransactionId(String requestId) {
        try {
            String transactionId = aerospikeCommands.get(
                    AerospikeSet.IDEMPOTENCY_CACHE,
                    requestId,
                    String.class
            );
            return Optional.ofNullable(transactionId);
        } catch (Exception e) {
            // Aerospike read failure must not block transaction processing.
            // Log and treat as cache miss so the request proceeds normally.
            System.err.println("[IdempotencyCache] Read failed for requestId=" + requestId + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String requestId, String transactionId) {
        try {
            aerospikeCommands.put(
                    AerospikeSet.IDEMPOTENCY_CACHE,
                    requestId,
                    transactionId
            );
        } catch (Exception e) {
            // Aerospike write failure is non-fatal: the DB unique constraint on
            // request_id prevents actual duplicate processing.
            System.err.println("[IdempotencyCache] Write failed for requestId=" + requestId + ": " + e.getMessage());
        }
    }
}

