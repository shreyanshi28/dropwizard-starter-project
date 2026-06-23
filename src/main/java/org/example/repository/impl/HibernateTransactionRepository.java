package org.example.repository.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.entity.Transaction;
import org.example.models.enums.TransactionState;
import org.example.repository.TransactionRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

@Singleton
public class HibernateTransactionRepository implements TransactionRepository {

    private final SessionFactory sessionFactory;

    @Inject
    public HibernateTransactionRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Transaction> findById(String transactionId) {
        return Optional.ofNullable(
                currentSession().find(Transaction.class, transactionId)
        );
    }

    @Override
    public Optional<Transaction> findByRequestId(String requestId) {
        return currentSession()
                .createQuery(
                        "FROM Transaction WHERE requestId = :requestId",
                        Transaction.class
                )
                .setParameter("requestId", requestId)
                .uniqueResultOptional();
    }

    @Override
    public List<Transaction> findByStatus(TransactionState status) {
        return currentSession()
                .createQuery(
                        "FROM Transaction WHERE status = :status ORDER BY createdAt ASC",
                        Transaction.class
                )
                .setParameter("status", status)
                .list();
    }

    @Override
    public void save(Transaction transaction) {
        currentSession().persist(transaction);
    }

    @Override
    public void update(Transaction transaction) {
        currentSession().merge(transaction);
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }
}

