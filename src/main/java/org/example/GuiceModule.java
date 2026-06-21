package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.config.DatabaseConfig;
import org.example.config.RabbitMqConfig;
import org.example.db.MariaDbCommands;
import org.example.messaging.RabbitMqService;
import org.example.messaging.actor.OrderCreatedActor;
import org.example.storage.AerospikeCommands;
import org.example.web.SampleResource;
import org.example.web.SwaggerUiResource;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GuiceModule extends AbstractModule {

    private final AppConfiguration configuration;

    public GuiceModule(AppConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    protected void configure() {

        // Resources
        bind(SampleResource.class);
        bind(SwaggerUiResource.class);
    }

    @Provides
    @Singleton
    public DataSource provideDataSource() {

        DatabaseConfig db =
                configuration.getDatabase();

        HikariConfig hikariConfig =
                new HikariConfig();

        hikariConfig.setJdbcUrl(
                db.getUrl());

        hikariConfig.setUsername(
                db.getUser());

        hikariConfig.setPassword(
                db.getPassword());

        hikariConfig.setMaximumPoolSize(
                db.getMaxPoolSize());

        hikariConfig.setMinimumIdle(
                db.getMinIdle());

        hikariConfig.setConnectionTimeout(
                db.getConnectionTimeoutMs());

        hikariConfig.setIdleTimeout(
                db.getIdleTimeoutMs());

        hikariConfig.setMaxLifetime(
                db.getMaxLifetimeMs());

        hikariConfig.setPoolName(
                "mariadb-pool");

        return new HikariDataSource(
                hikariConfig);
    }

    @Provides
    @Singleton
    public MariaDbCommands provideMariaDbCommands(
            DataSource dataSource) {

        return new MariaDbCommands(dataSource);
    }

    @Provides
    @Singleton
    public AerospikeCommands provideAerospikeCommands(
            ObjectMapper objectMapper) {

        return new AerospikeCommands(
                configuration.getAerospike(),
                objectMapper);
    }


    @Provides
    @Singleton
    public RabbitMqService provideRabbitMqService(
            ObjectMapper objectMapper) {

        RabbitMqConfig config =
                configuration.getRabbitmq();

        RabbitMqService service =
                new RabbitMqService(
                        config.getHost(),
                        config.getPort(),
                        config.getUser(),
                        config.getPassword(),
                        objectMapper);

        service.startConsumers(
                List.of(
                        new OrderCreatedActor()
                ));

        return service;
    }

    @Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {

        return new ObjectMapper();
    }

    @Provides
    @Singleton
    public ExecutorService provideExecutorService() {

        return Executors.newFixedThreadPool(10);
    }
}
