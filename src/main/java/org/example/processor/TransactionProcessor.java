package org.example.processor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.example.cache.IdempotencyCache;
import org.example.db.TransactionManager;
import org.example.entity.Account;
import org.example.entity.Transaction;
import org.example.factory.TransactionStrategyFactory;
import org.example.factory.TransactionValidationChainFactory;
import org.example.models.dto.TransactionContext;
import org.example.models.dto.TransferRequest;
import org.example.models.dto.TransferResponse;
import org.example.models.enums.TransactionState;
import org.example.models.enums.TransactionType;
import org.example.models.error.ErrorCode;
import org.example.models.error.ServiceException;
import org.example.models.error.TransactionSystemError;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Core transaction processor that implements the Template Method pattern.
 *
 * <p><b>Processing workflow (happy path):</b>
 * <ol>
 *   <li>Fast idempotency check against Aerospike cache.</li>
 *   <li>DB-level idempotency check (handles Aerospike write-miss scenario).</li>
 *   <li>Guard: reject same-account transfers.</li>
 *   <li>TX-1: Persist transaction record with status {@code PENDING}.</li>
 *   <li>TX-2: Pessimistic-lock both accounts in sorted ID order (deadlock prevention),
 *       run the validation chain, execute the strategy, mark {@code COMPLETED}.</li>
 *   <li>Write requestId → transactionId to Aerospike (outside DB transaction).</li>
 * </ol>
 *
 * <p><b>Failure path:</b>
 * TX-2 is rolled back.  TX-3 persists the {@code FAILED} status and failure reason.
 * The original exception is re-thrown so the REST layer can map it to an HTTP error.
 *
 * <p><b>Thread safety:</b>
 * The processor is stateless; all mutable state lives in the {@code TransactionContext}
 * which is created per request on the calling thread.  Hibernate sessions are
 * thread-local (current_session_context_class=thread), so concurrent requests do not
 * share sessions.
 *
 * <p><b>Deadlock prevention:</b>
 * Both accounts are always locked in ascending {@code accountId} lexicographic order.
 * Any two concurrent threads that touch the same pair of accounts acquire locks in the
 * same order, eliminating the "hold-and-wait" cycle that causes deadlocks.
 *
 * <p><b>Double-spend prevention:</b>
 * Accounts are locked with {@code PESSIMISTIC_WRITE} before the balance check, so the
 * balance read is serialized with any concurrent update.
 * then runs against the locked, up-to-date balance value.
 */
@Singleton
@Slf4j
public class TransactionProcessor {

    private final TransactionManager                 transactionManager;
    private final AccountRepository                  accountRepository;
    private final TransactionRepository              transactionRepository;
    private final IdempotencyCache                   idempotencyCache;
    private final TransactionValidationChainFactory  validationChainFactory;
    private final TransactionStrategyFactory         strategyFactory;

    @Inject
    public TransactionProcessor(
            TransactionManager transactionManager,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            IdempotencyCache idempotencyCache,
            TransactionValidationChainFactory validationChainFactory,
            TransactionStrategyFactory strategyFactory
    ) {
        this.transactionManager     = transactionManager;
        this.accountRepository      = accountRepository;
        this.transactionRepository  = transactionRepository;
        this.idempotencyCache       = idempotencyCache;
        this.validationChainFactory = validationChainFactory;
        this.strategyFactory        = strategyFactory;
    }

    // ── Public entry point ────────────────────────────────────────────────────

    /**
     * Processes a {@link TransferRequest} for the given {@code transactionType}.
     *
     * <p>Passing the type as a parameter (rather than hard-coding it) keeps this
     * processor open for extension: new types work without modifying this class.
     */
    public TransferResponse process(TransferRequest request, TransactionType transactionType) {

        // ── Step 1: Fast idempotency check (Aerospike) ────────────────────────
        Optional<String> cached = idempotencyCache.getTransactionId(request.getRequestId());
        if (cached.isPresent()) {
            log.info("Idempotency hit (Aerospike) for requestId=" + request.getRequestId());
            return buildDuplicateResponse(cached.get());
        }

        // ── Step 2: DB-level idempotency check (handles Aerospike write-miss) ─
        Optional<Transaction> dbExisting = transactionManager.execute(
                () -> transactionRepository.findByRequestId(request.getRequestId())
        );
        if (dbExisting.isPresent()) {
            Transaction existing = dbExisting.get();
            log.info("Idempotency hit (DB) for requestId=" + request.getRequestId());
            return buildDuplicateResponse(existing.getId());
        }

        // ── Step 3: Same-account guard ────────────────────────────────────────
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw TransactionSystemError.raise(
                    ErrorCode.SAME_ACCOUNT_TRANSFER,
                    "Source and destination accounts must be different"
            );
        }

        // ── Step 4 (TX-1): Create transaction record (PENDING) ────────────────
        String transactionId = UUID.randomUUID().toString();

        transactionManager.execute(() -> {
            Transaction txn = Transaction.builder()
                    .id(transactionId)
                    .requestId(request.getRequestId())
                    .transactionType(transactionType)
                    .status(TransactionState.PENDING)
                    .amount(request.getAmount())
                    .sourceAccountId(request.getSourceAccountId())
                    .destinationAccountId(request.getDestinationAccountId())
                    .build();
            transactionRepository.save(txn);
            return null;
        });

        // ── Steps 5-11 (TX-2): Lock → validate → execute → complete ──────────
        try {
            transactionManager.execute(() -> {
                // Load the persisted transaction inside this session
                Transaction txn = transactionRepository.findById(transactionId)
                        .orElseThrow(() -> TransactionSystemError.raise(ErrorCode.INTERNAL_ERROR,
                                "Transaction record not found immediately after creation"));

                // Deadlock-safe account locking: always acquire in ascending ID order
                String srcId = request.getSourceAccountId();
                String dstId = request.getDestinationAccountId();
                List<String> sortedIds = Stream.of(srcId, dstId).sorted().toList();

                Account first = accountRepository.lockById(sortedIds.get(0))
                        .orElseThrow(() -> TransactionSystemError.raise(ErrorCode.ACCOUNT_NOT_FOUND,
                                "Account not found: " + sortedIds.get(0)));

                Account second = accountRepository.lockById(sortedIds.get(1))
                        .orElseThrow(() -> TransactionSystemError.raise(ErrorCode.ACCOUNT_NOT_FOUND,
                                "Account not found: " + sortedIds.get(1)));

                // Map locked accounts back to semantic roles
                Account sourceAccount      = sortedIds.get(0).equals(srcId) ? first : second;
                Account destinationAccount = sortedIds.get(0).equals(dstId) ? first : second;

                // Build shared context
                TransactionContext context = TransactionContext.builder()
                        .request(request)
                        .transaction(txn)
                        .sourceAccount(sourceAccount)
                        .destinationAccount(destinationAccount)
                        .build();

                // Mark IN_PROCESS (validation + execution phase)
                txn.setStatus(TransactionState.IN_PROCESS);

                // Execute validation chain for this transaction type
                validationChainFactory.getChain(transactionType).validate(context);

                // Execute the strategy (debit/credit + ledger entries)
                strategyFactory.getStrategy(transactionType).execute(context);

                // Mark COMPLETED
                txn.setStatus(TransactionState.COMPLETED);
                transactionRepository.update(txn);

                return null;
            });

            // ── Step 12: Write to Aerospike idempotency cache (outside DB tx) ─
            idempotencyCache.put(request.getRequestId(), transactionId);

            return TransferResponse.builder()
                    .transactionId(transactionId)
                    .status(TransactionState.COMPLETED.name())
                    .message("Transfer completed successfully")
                    .build();

        } catch (Exception e) {
            // ── Failure path (TX-3): persist FAILED status ──────────────────
            persistFailedStatus(transactionId, e.getMessage());

            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw TransactionSystemError.raise(
                    ErrorCode.INTERNAL_ERROR,
                    "Transaction processing failed: " + e.getMessage()
            );
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Saves {@code FAILED} status in a new transaction so the record persists
     * even though TX-2 was rolled back.
     */
    private void persistFailedStatus(String transactionId, String reason) {
        try {
            transactionManager.execute(() -> {
                transactionRepository.findById(transactionId).ifPresent(t -> {
                    t.setStatus(TransactionState.FAILED);
                    t.setFailureReason(truncate(reason, 500));
                    transactionRepository.update(t);
                });
                return null;
            });
        } catch (Exception saveError) {
            // Non-fatal: log and continue so the original exception propagates
            log.warn("Failed to persist FAILED status for txId=" + transactionId, saveError);
        }
    }

    private TransferResponse buildDuplicateResponse(String transactionId) {
        return TransferResponse.builder()
                .transactionId(transactionId)
                .status(TransactionState.COMPLETED.name())
                .message("Duplicate request – returning existing transaction result")
                .build();
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) return "Unknown error";
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}

