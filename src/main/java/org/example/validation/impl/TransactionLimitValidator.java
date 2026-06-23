package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

import java.math.BigDecimal;

/**
 * Enforces a per-transaction maximum amount limit.
 *
 * <p>The current hard limit is {@value #MAX_TRANSACTION_AMOUNT_STR}.
 * To make this configurable, inject an {@code AppConfiguration} and read
 * the limit from config.yml without modifying any other validators.
 */


//This has a basic check for now, in future we can make it extensible by defining config driven daily limits + cross checking all transactions against a user
@Singleton
public class TransactionLimitValidator implements ValidationRule {

    private static final String MAX_TRANSACTION_AMOUNT_STR = "100.00";
    private static final BigDecimal MAX_TRANSACTION_AMOUNT = new BigDecimal(MAX_TRANSACTION_AMOUNT_STR);

    @Override
    public void validate(TransactionContext context) {
        BigDecimal amount = context.getRequest().getAmount();

        if (amount.compareTo(MAX_TRANSACTION_AMOUNT) > 0) {
            throw TransactionSystemError.raise(
                    ErrorCode.TRANSACTION_LIMIT_EXCEEDED,
                    String.format(
                            "Transaction amount %s exceeds the maximum allowed limit of %s",
                            amount.toPlainString(),
                            MAX_TRANSACTION_AMOUNT_STR
                    )
            );
        }
    }


}

