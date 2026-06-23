package org.example.wallet;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.db.TransactionManager;

import java.util.List;
import java.util.Optional;

@Singleton
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionManager tx;

    @Inject
    public WalletService(WalletRepository walletRepository, TransactionManager tx) {
        this.walletRepository = walletRepository;
        this.tx = tx;
    }

    public Wallet create(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId is required");
        }

        return tx.execute(() -> {
            Wallet wallet = new Wallet();
            wallet.setUserId(userId.trim());
            wallet.setBalance(0);
            return walletRepository.save(wallet);
        });
    }

    public Optional<Wallet> findById(Long walletId) {
        return tx.execute(() ->
                walletRepository.findById(walletId));
    }

    public List<Wallet> findAll() {
        return tx.execute(walletRepository::findAll);
    }

    public Optional<Wallet> findByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return Optional.empty();
        }

        return tx.execute(() ->
                walletRepository.findByUserId(userId.trim()));
    }
}



