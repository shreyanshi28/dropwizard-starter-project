package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

/**
 * Ensures the destination account was loaded into the context (i.e., it exists in the DB).
 */
@Singleton
public class DestinationAccountExistsValidator implements ValidationRule {

    @Override
    public void validate(TransactionContext context) {
        if (context.getDestinationAccount() == null) {
            throw TransactionSystemError.raise(
                    ErrorCode.ACCOUNT_NOT_FOUND,
                    "Destination account not found: " + context.getRequest().getDestinationAccountId()
            );
        }
    }
}

