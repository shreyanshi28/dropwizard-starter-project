package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

/**
 * Ensures the source account was loaded into the context (i.e., it exists in the DB).
 */
@Singleton
public class SourceAccountExistsValidator implements ValidationRule {

    @Override
    public void validate(TransactionContext context) {
        if (context.getSourceAccount() == null) {
            throw TransactionSystemError.raise(
                    ErrorCode.ACCOUNT_NOT_FOUND,
                    "Source account not found: " + context.getRequest().getSourceAccountId()
            );
        }
    }
}

