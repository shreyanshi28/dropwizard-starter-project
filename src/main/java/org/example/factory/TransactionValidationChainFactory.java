package org.example.factory;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.models.enums.TransactionType;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationChain;
import org.example.validation.chain.TransferValidationChain;

import java.util.EnumMap;

/**
 * Factory that resolves the correct {@link ValidationChain} for a given
 * {@link TransactionType}.
 *
 * <p><b>Adding a new transaction type:</b>
 * <ol>
 *   <li>Create a new {@link ValidationChain} implementation.</li>
 *   <li>Inject it here and put it in the {@code chains} map.</li>
 *   <li>No other class needs modification.</li>
 * </ol>
 */
@Singleton
public class TransactionValidationChainFactory {

    private final EnumMap<TransactionType, ValidationChain> chains;

    @Inject
    public TransactionValidationChainFactory(TransferValidationChain transferValidationChain) {
        chains = new EnumMap<>(TransactionType.class);
        chains.put(TransactionType.ACCOUNT_TRANSFER, transferValidationChain);
        // Future: chains.put(TransactionType.CASH_DEPOSIT, depositValidationChain);
        // Future: chains.put(TransactionType.CASH_WITHDRAWAL, withdrawalValidationChain);
    }

    public ValidationChain getChain(TransactionType type) {
        ValidationChain chain = chains.get(type);
        if (chain == null) {
            throw TransactionSystemError.raise(
                    ErrorCode.INTERNAL_ERROR,
                    "No validation chain registered for transaction type: " + type
            );
        }
        return chain;
    }
}

