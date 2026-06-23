package org.example.validation.impl;

import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.enums.AccountState;
import org.example.models.error.ErrorCode;
import org.example.models.error.TransactionSystemError;
import org.example.validation.ValidationRule;

/**
 * Ensures the source account is in {@link AccountState#ACTIVE} state.
 */
@Singleton
public class SourceAccountActiveValidator implements ValidationRule {

    @Override
    public void validate(TransactionContext context) {
        if (context.getSourceAccount().getStatus() != AccountState.ACTIVE) {
            throw TransactionSystemError.raise(
                    ErrorCode.ACCOUNT_INACTIVE,
                    "Source account is not active: " + context.getRequest().getSourceAccountId()
            );
        }
    }
}

