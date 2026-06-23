package org.example.repository.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.example.entity.LedgerEntry;
import org.example.repository.LedgerRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

@Singleton
public class HibernateLedgerRepository implements LedgerRepository {

    private final SessionFactory sessionFactory;

    @Inject
    public HibernateLedgerRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(LedgerEntry ledgerEntry) {
        currentSession().persist(ledgerEntry);
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }
}

