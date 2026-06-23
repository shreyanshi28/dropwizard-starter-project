package org.example.validation.chain;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.models.dto.TransactionContext;
import org.example.models.error.ServiceException;
import org.example.validation.ValidationChain;
import org.example.validation.ValidationRule;
import org.example.validation.impl.BalanceValidator;
import org.example.validation.impl.DestinationAccountActiveValidator;
import org.example.validation.impl.DestinationAccountExistsValidator;
import org.example.validation.impl.PositiveAmountValidator;
import org.example.validation.impl.SourceAccountActiveValidator;
import org.example.validation.impl.SourceAccountExistsValidator;
import org.example.validation.impl.TransactionLimitValidator;

import java.util.List;

/**
 * Validation chain for Account-to-Account transfers.
 *
 * <p>Validators are executed sequentially. The first failure short-circuits the chain.
 * Adding or reordering validators here does not require changes to the processor
 * or any other existing class (Open/Closed Principle).
 */
@Singleton
public class TransferValidationChain implements ValidationChain {

    private final List<ValidationRule> validators;

    @Inject
    public TransferValidationChain(
            PositiveAmountValidator positiveAmountValidator,
            SourceAccountExistsValidator sourceAccountExistsValidator,
            DestinationAccountExistsValidator destinationAccountExistsValidator,
            SourceAccountActiveValidator sourceAccountActiveValidator,
            DestinationAccountActiveValidator destinationAccountActiveValidator,
            BalanceValidator balanceValidator,
            TransactionLimitValidator transactionLimitValidator
    ) {
        // Order matters: cheap/structural checks first, expensive balance checks last
        this.validators = List.of(
                positiveAmountValidator,
                sourceAccountExistsValidator,
                destinationAccountExistsValidator,
                sourceAccountActiveValidator,
                destinationAccountActiveValidator,
                balanceValidator,
                transactionLimitValidator
        );
    }

    @Override
    public void validate(TransactionContext context) throws ServiceException {
        for (ValidationRule rule : validators) {
            rule.validate(context);
        }
    }
}

