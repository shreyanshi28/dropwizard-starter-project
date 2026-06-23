package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

import java.math.BigDecimal;

/**
 * Ensures the source account has sufficient balance to cover the requested amount.
 *
 * <p>This validator runs after accounts are pessimistically locked, so the balance
 * read is consistent and prevents double-spend races.
 */
@Singleton
public class BalanceValidator implements ValidationRule {

    @Override
    public void validate(TransactionContext context) {
        BigDecimal available = context.getSourceAccount().getBalance();
        BigDecimal required  = context.getRequest().getAmount();

        if (available.compareTo(required) < 0) {
            throw TransactionSystemError.raise(
                    ErrorCode.INSUFFICIENT_BALANCE,
                    String.format(
                            "Insufficient balance. Available: %s, Required: %s",
                            available.toPlainString(),
                            required.toPlainString()
                    )
            );
        }
    }
}

