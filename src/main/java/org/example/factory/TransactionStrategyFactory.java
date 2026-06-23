package org.example.factory;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.models.enums.TransactionType;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.strategy.TransactionStrategy;
import org.example.strategy.impl.AccountTransferStrategy;

import java.util.EnumMap;

/**
 * Factory that resolves the correct {@link TransactionStrategy} for a given
 * {@link TransactionType}.
 *
 * <p><b>Adding a new transaction type:</b>
 * <ol>
 *   <li>Create a new {@link TransactionStrategy} implementation.</li>
 *   <li>Inject it here and put it in the {@code strategies} map.</li>
 *   <li>No other class needs modification.</li>
 * </ol>
 */
@Singleton
public class TransactionStrategyFactory {

    private final EnumMap<TransactionType, TransactionStrategy> strategies;

    @Inject
    public TransactionStrategyFactory(AccountTransferStrategy accountTransferStrategy) {
        strategies = new EnumMap<>(TransactionType.class);
        strategies.put(TransactionType.ACCOUNT_TRANSFER, accountTransferStrategy);
        // Future: strategies.put(TransactionType.CASH_DEPOSIT, cashDepositStrategy);
        // Future: strategies.put(TransactionType.CASH_WITHDRAWAL, cashWithdrawalStrategy);
    }

    public TransactionStrategy getStrategy(TransactionType type) {
        TransactionStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw TransactionSystemError.raise(
                    ErrorCode.INTERNAL_ERROR,
                    "No strategy registered for transaction type: " + type
            );
        }
        return strategy;
    }
}

