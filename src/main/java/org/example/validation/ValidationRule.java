package org.example.validation;

import org.example.models.dto.TransactionContext;
import org.example.models.error.ServiceException;

/**
 * Single validation rule following the Chain of Responsibility pattern.
 *
 * <p>Each implementation is stateless and focuses on one validation concern.
 * Implementations must throw {@link ServiceException} on failure.
 */
public interface ValidationRule {

    void validate(TransactionContext context) throws ServiceException;
}

