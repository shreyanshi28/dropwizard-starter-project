package org.example.repository;

import org.example.entity.LedgerEntry;

public interface LedgerRepository {

    void save(LedgerEntry ledgerEntry);
}

