package org.example.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.models.dto.TransferRequest;
import org.example.models.dto.TransferResponse;
import org.example.models.enums.TransactionType;
import org.example.processor.TransactionProcessor;

/**
 * Application service for transaction operations.
 *
 * <p>Owns the mapping from business operation (transfer) to
 * {@link TransactionType} and delegates actual processing to the processor.
 * Keeps the REST resource free of orchestration logic.
 */
@Singleton
public class TransactionService {

    private final TransactionProcessor processor;

    @Inject
    public TransactionService(TransactionProcessor processor) {
        this.processor = processor;
    }

    /**
     * Initiates an account-to-account fund transfer.
     *
     * @param request validated transfer request
     * @return transfer response with transactionId and final status
     */
    public TransferResponse transfer(TransferRequest request) {

        //userId level
        // rate limit
        return processor.process(request, TransactionType.ACCOUNT_TRANSFER);
        // response translator
    }
}

