package org.example.repository.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.entity.Account;
import org.example.repository.AccountRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import javax.persistence.LockModeType;
import java.util.Optional;

@Singleton
public class HibernateAccountRepository implements AccountRepository {

    private final SessionFactory sessionFactory;

    @Inject
    public HibernateAccountRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Account> findById(String accountId) {
        return Optional.ofNullable(
                currentSession().find(Account.class, accountId)
        );
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return currentSession()
                .createQuery(
                        "FROM Account WHERE accountNumber = :accountNumber",
                        Account.class
                )
                .setParameter("accountNumber", accountNumber)
                .uniqueResultOptional();
    }

    @Override
    public Optional<Account> lockById(String accountId) {
        return Optional.ofNullable(
                currentSession().find(
                        Account.class,
                        accountId,
                        LockModeType.PESSIMISTIC_WRITE
                )
        );
    }

    @Override
    public void save(Account account) {
        currentSession().persist(account);
    }

    @Override
    public void update(Account account) {
        currentSession().merge(account);
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }
}

