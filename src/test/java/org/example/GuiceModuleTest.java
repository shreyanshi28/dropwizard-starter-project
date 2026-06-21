package org.example;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.db.MariaDbCommands;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GuiceModuleTest {

    private HikariDataSource dataSource;

    @AfterEach
    void cleanup() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    @Test
    void injectorProvidesMariaDbCommandsAndDataSource() {

        Injector injector =
                Guice.createInjector(
                        new AbstractModule() {

                            @Override
                            protected void configure() {

                                HikariConfig config =
                                        new HikariConfig();

                                config.setJdbcUrl(
                                        "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");

                                config.setUsername("sa");
                                config.setPassword("");

                                config.setMaximumPoolSize(2);

                                dataSource =
                                        new HikariDataSource(config);

                                bind(DataSource.class)
                                        .toInstance(dataSource);

                                bind(MariaDbCommands.class)
                                        .toInstance(
                                                new MariaDbCommands(
                                                        dataSource));
                            }
                        });

        DataSource ds =
                injector.getInstance(
                        DataSource.class);

        MariaDbCommands mariaDbCommands =
                injector.getInstance(
                        MariaDbCommands.class);

        assertNotNull(ds);
        assertNotNull(mariaDbCommands);
    }
}