package org.example.repository;

import org.example.entity.Account;

import java.util.Optional;

public interface AccountRepository {

    Optional<Account> findById(String accountId);

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> lockById(String accountId);

    void save(Account account);

    void update(Account account);
}

