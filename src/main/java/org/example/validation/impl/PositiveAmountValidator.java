package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

import java.math.BigDecimal;

/**
 * Ensures the transaction amount is strictly positive.
 */
@Singleton
public class PositiveAmountValidator implements ValidationRule {

    @Override
    public void validate(TransactionContext context) {
        BigDecimal amount = context.getRequest().getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw TransactionSystemError.raise(
                    ErrorCode.INVALID_AMOUNT,
                    "Transaction amount must be greater than zero"
            );
        }
    }
}

