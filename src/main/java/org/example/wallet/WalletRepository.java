package org.example.wallet;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.db.AdvancedRepository;
import org.example.db.PageRequest;
import org.example.db.PageResult;
import org.hibernate.SessionFactory;

import java.util.Optional;

@Singleton
public class WalletRepository extends AdvancedRepository<Wallet, Long> {

    @Inject
    public WalletRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Wallet.class);
    }

    public Optional<Wallet> findByUserId(String userId) {
        return Optional.ofNullable(
                unique(
                        "FROM Wallet WHERE userId = ?1",
                        userId));
    }

    public PageResult<Wallet> findPage(PageRequest pageRequest) {
        return page(
                "FROM Wallet ORDER BY id ASC",
                "SELECT COUNT(*) FROM Wallet",
                pageRequest);
    }
}



