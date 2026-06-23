package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.config.DatabaseConfig;
import org.example.db.HibernateUtil;
import org.example.messaging.RabbitMqService;
import org.example.storage.AerospikeCommands;
import org.example.web.SampleResource;
import org.example.web.SwaggerUiResource;
import org.example.web.WalletResource;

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
        org.hibernate.SessionFactory sessionFactory = HibernateUtil.buildSessionFactory(ds, org.example.wallet.Wallet.class);
        bind(org.hibernate.SessionFactory.class).toInstance(sessionFactory);

        // Transaction manager and repository/service bindings
        org.example.db.TransactionManager tx = new org.example.db.TransactionManager(sessionFactory);
        bind(org.example.db.TransactionManager.class).toInstance(tx);
        bind(org.example.wallet.WalletRepository.class);
        bind(org.example.wallet.WalletService.class);

        // Object mapper, aerospike and rabbit bindings
        ObjectMapper objectMapper = new ObjectMapper();
        bind(ObjectMapper.class).toInstance(objectMapper);

        AerospikeCommands aero = new AerospikeCommands(configuration.getAerospike(), objectMapper);
        bind(AerospikeCommands.class).toInstance(aero);

        RabbitMqService rmq = new RabbitMqService(configuration.getRabbitmq().getHost(), configuration.getRabbitmq().getPort(), configuration.getRabbitmq().getUser(), configuration.getRabbitmq().getPassword(), objectMapper);
        rmq.startConsumers(java.util.List.of());
        bind(RabbitMqService.class).toInstance(rmq);

        // Resources
        bind(SampleResource.class);
        bind(WalletResource.class);
        bind(SwaggerUiResource.class);
    }

    @com.google.inject.Provides
    @com.google.inject.Singleton
    public ExecutorService provideExecutorService() {

        return Executors.newFixedThreadPool(10);
    }
}
