package org.example.strategy.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.entity.Account;
import org.example.entity.LedgerEntry;
import org.example.models.dto.TransactionContext;
import org.example.models.enums.LedgerEntryType;
import org.example.repository.AccountRepository;
import org.example.repository.LedgerRepository;
import org.example.strategy.TransactionStrategy;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Executes an Account-to-Account fund transfer.
 *
 * <p><b>Double-entry bookkeeping:</b>
 * <ul>
 *   <li>DEBIT  – source account (balance decreases)</li>
 *   <li>CREDIT – destination account (balance increases)</li>
 * </ul>
 *
 * <p>Both accounts are already pessimistically locked by the processor before
 * this strategy is invoked, so no additional locking is needed here.
 * Balances are updated atomically within the same database transaction.
 */
@Singleton
public class AccountTransferStrategy implements TransactionStrategy {

    private final AccountRepository accountRepository;
    private final LedgerRepository  ledgerRepository;

    @Inject
    public AccountTransferStrategy(
            AccountRepository accountRepository,
            LedgerRepository ledgerRepository
    ) {
        this.accountRepository = accountRepository;
        this.ledgerRepository  = ledgerRepository;
    }

    @Override
    public void execute(TransactionContext context) {
        Account    source      = context.getSourceAccount();
        Account    destination = context.getDestinationAccount();
        String     transactionId = context.getTransaction().getId();
        BigDecimal amount        = context.getRequest().getAmount();

        // ── Debit source ──────────────────────────────────────────────────────
        BigDecimal srcBalanceBefore = source.getBalance();
        BigDecimal srcBalanceAfter  = srcBalanceBefore.subtract(amount);

        source.setBalance(srcBalanceAfter);
        accountRepository.update(source);

        ledgerRepository.save(
                buildEntry(
                        transactionId,
                        source.getId(),
                        LedgerEntryType.DEBIT,
                        amount,
                        srcBalanceBefore,
                        srcBalanceAfter,
                        "Debit: transfer to account " + destination.getId()
                )
        );

        // ── Credit destination ────────────────────────────────────────────────
        BigDecimal dstBalanceBefore = destination.getBalance();
        BigDecimal dstBalanceAfter  = dstBalanceBefore.add(amount);

        destination.setBalance(dstBalanceAfter);
        accountRepository.update(destination);

        ledgerRepository.save(
                buildEntry(
                        transactionId,
                        destination.getId(),
                        LedgerEntryType.CREDIT,
                        amount,
                        dstBalanceBefore,
                        dstBalanceAfter,
                        "Credit: transfer from account " + source.getId()
                )
        );
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private LedgerEntry buildEntry(
            String transactionId,
            String accountId,
            LedgerEntryType entryType,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            String remarks
    ) {
        return LedgerEntry.builder()
                .id(UUID.randomUUID().toString())
                .transactionId(transactionId)
                .accountId(accountId)
                .entryType(entryType)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .remarks(remarks)
                .build();
    }
}

