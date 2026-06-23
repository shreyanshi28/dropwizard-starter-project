package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.cache.AerospikeIdempotencyCache;
import org.example.cache.IdempotencyCache;
import org.example.config.DatabaseConfig;
import org.example.db.HibernateUtil;
import org.example.entity.Account;
import org.example.entity.LedgerEntry;
import org.example.entity.Transaction;
import org.example.factory.TransactionStrategyFactory;
import org.example.factory.TransactionValidationChainFactory;
import org.example.models.error.GenericExceptionMapper;
import org.example.models.error.ServiceExceptionMapper;
import org.example.processor.TransactionProcessor;
import org.example.repository.AccountRepository;
import org.example.repository.LedgerRepository;
import org.example.repository.TransactionRepository;
import org.example.repository.impl.HibernateAccountRepository;
import org.example.repository.impl.HibernateLedgerRepository;
import org.example.repository.impl.HibernateTransactionRepository;
import org.example.service.TransactionService;
import org.example.storage.AerospikeCommands;
import org.example.strategy.impl.AccountTransferStrategy;
import org.example.validation.chain.TransferValidationChain;
import org.example.validation.impl.BalanceValidator;
import org.example.validation.impl.DestinationAccountActiveValidator;
import org.example.validation.impl.DestinationAccountExistsValidator;
import org.example.validation.impl.PositiveAmountValidator;
import org.example.validation.impl.SourceAccountActiveValidator;
import org.example.validation.impl.SourceAccountExistsValidator;
import org.example.validation.impl.TransactionLimitValidator;
import org.example.web.SwaggerUiResource;
import org.example.web.TransactionResource;

import javax.sql.DataSource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GuiceModule extends AbstractModule {
    private final AppConfiguration configuration;

    public GuiceModule(AppConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    protected void configure() {
        // DataSource (non-sharded default)
        HikariConfig hikariConfig = new HikariConfig();
        DatabaseConfig db = configuration.getDatabase();
        hikariConfig.setJdbcUrl(db.getUrl());
        hikariConfig.setUsername(db.getUser());
        hikariConfig.setPassword(db.getPassword());
        hikariConfig.setMaximumPoolSize(Math.max(2, db.getMaxPoolSize()));
        hikariConfig.setMinimumIdle(Math.max(1, db.getMinIdle()));
        hikariConfig.setConnectionTimeout(db.getConnectionTimeoutMs());
        hikariConfig.setIdleTimeout(db.getIdleTimeoutMs());
        hikariConfig.setMaxLifetime(db.getMaxLifetimeMs());
        DataSource ds = new HikariDataSource(hikariConfig);

        // Bind DataSource
        bind(DataSource.class).toInstance(ds);

        // Build a Hibernate SessionFactory for repositories and bind it
        org.hibernate.SessionFactory sessionFactory = HibernateUtil.buildSessionFactory(
                ds,
                Account.class,
                Transaction.class,
                LedgerEntry.class
        );
        bind(org.hibernate.SessionFactory.class).toInstance(sessionFactory);

        // Transaction manager and repository/service bindings
        org.example.db.TransactionManager tx = new org.example.db.TransactionManager(sessionFactory);
        bind(org.example.db.TransactionManager.class).toInstance(tx);

        // Repository bindings
        bind(AccountRepository.class).to(HibernateAccountRepository.class);
        bind(TransactionRepository.class).to(HibernateTransactionRepository.class);
        bind(LedgerRepository.class).to(HibernateLedgerRepository.class);

        // Object mapper, aerospike and rabbit bindings
        ObjectMapper objectMapper = new ObjectMapper();
        bind(ObjectMapper.class).toInstance(objectMapper);

        AerospikeCommands aero = new AerospikeCommands(configuration.getAerospike(), objectMapper);
        bind(AerospikeCommands.class).toInstance(aero);

        // ── Cache ─────────────────────────────────────────────────────────────
        bind(IdempotencyCache.class).to(AerospikeIdempotencyCache.class);

        // ── Validators ────────────────────────────────────────────────────────
        bind(PositiveAmountValidator.class);
        bind(SourceAccountExistsValidator.class);
        bind(DestinationAccountExistsValidator.class);
        bind(SourceAccountActiveValidator.class);
        bind(DestinationAccountActiveValidator.class);
        bind(BalanceValidator.class);
        bind(TransactionLimitValidator.class);

        // ── Validation chains ─────────────────────────────────────────────────
        bind(TransferValidationChain.class);
        bind(TransactionValidationChainFactory.class);

        // ── Strategies ────────────────────────────────────────────────────────
        bind(AccountTransferStrategy.class);
        bind(TransactionStrategyFactory.class);

        // ── Processor / Service ───────────────────────────────────────────────
        bind(TransactionProcessor.class);
        bind(TransactionService.class);

        // ── Exception mappers ─────────────────────────────────────────────────
        bind(ServiceExceptionMapper.class);
        bind(GenericExceptionMapper.class);

        // Resources
        bind(SwaggerUiResource.class);
        bind(TransactionResource.class);
    }

    @com.google.inject.Provides
    @com.google.inject.Singleton
    public ExecutorService provideExecutorService() {

        return Executors.newFixedThreadPool(10);
    }
}
