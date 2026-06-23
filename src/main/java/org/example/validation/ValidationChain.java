package org.example.validation;

import org.example.models.dto.TransactionContext;
import org.example.models.error.ServiceException;

/**
 * Composite of {@link ValidationRule}s for a specific transaction type.
 *
 * <p>Adding a new transaction type requires only a new {@code ValidationChain}
 * implementation registered in {@link org.example.factory.TransactionValidationChainFactory}.
 * No existing code is modified (Open/Closed Principle).
 */
public interface ValidationChain {

    void validate(TransactionContext context) throws ServiceException;
}

