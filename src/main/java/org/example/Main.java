package org.example;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.zaxxer.hikari.HikariDataSource;
import io.dropwizard.Application;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import org.example.messaging.RabbitMqService;
import org.example.storage.AerospikeCommands;
import org.example.web.SampleResource;
import org.example.web.SwaggerUiResource;
import org.example.web.WalletResource;

import javax.sql.DataSource;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class Main extends Application<AppConfiguration> {

    public static void main(String[] args) throws Exception {
        new Main().run(args);
    }

    @Override
    public String getName() {
        return "dropwizard-starter-project";
    }

    @Override
    public void initialize(Bootstrap<AppConfiguration> bootstrap) {
        // No initialization required currently
    }

    @Override
    public void run(
            AppConfiguration configuration,
            Environment environment) {

        final Injector injector =
                Guice.createInjector(
                        new GuiceModule(configuration));

        registerResources(environment, injector);

        registerOpenApi(environment);

        registerShutdownHooks(environment, injector);
    }

    private void registerResources(
            Environment environment,
            Injector injector) {

        environment.jersey().register(
                injector.getInstance(
                        SampleResource.class));

        environment.jersey().register(
                injector.getInstance(
                        WalletResource.class));

        environment.jersey().register(
                injector.getInstance(
                        SwaggerUiResource.class));
    }

    private void registerOpenApi(
            Environment environment) {

        OpenApiResource openApiResource =
                new OpenApiResource();

        SwaggerConfiguration swaggerConfig =
                new SwaggerConfiguration()
                        .resourcePackages(
                                Set.of("org.example.web"));

        openApiResource.setOpenApiConfiguration(
                swaggerConfig);

        environment.jersey().register(
                openApiResource);
    }

    private void registerShutdownHooks(
            Environment environment,
            Injector injector) {

        environment.lifecycle().manage(
                new Managed() {

                    @Override
                    public void start() {
                        // no-op
                    }

                    @Override
                    public void stop() {

                        shutdownRabbitMq(injector);

                        shutdownAerospike(injector);

                        shutdownDataSource(injector);

                        shutdownExecutor(injector);
                    }
                });
    }

    private void shutdownRabbitMq(
            Injector injector) {

        try {

            RabbitMqService rabbitMqService =
                    injector.getInstance(
                            RabbitMqService.class);

            if (rabbitMqService != null) {
                rabbitMqService.close();
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to shutdown RabbitMQ");

            e.printStackTrace();
        }
    }

    private void shutdownAerospike(
            Injector injector) {

        try {

            AerospikeCommands aerospikeCommands =
                    injector.getInstance(
                            AerospikeCommands.class);

            if (aerospikeCommands != null) {
                aerospikeCommands.close();
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to shutdown Aerospike");

            e.printStackTrace();
        }
    }

    private void shutdownDataSource(
            Injector injector) {

        try {

            DataSource dataSource =
                    injector.getInstance(
                            DataSource.class);

            if (dataSource instanceof HikariDataSource) {

                ((HikariDataSource) dataSource)
                        .close();
            }

            try {
                org.hibernate.SessionFactory sf = injector.getInstance(org.hibernate.SessionFactory.class);
                if (sf != null) sf.close();
            } catch (Exception ignored) {
                // session factory may not be bound in all deployments
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to shutdown DataSource");

            e.printStackTrace();
        }
    }

    private void shutdownExecutor(
            Injector injector) {

        try {

            ExecutorService executorService =
                    injector.getInstance(
                            ExecutorService.class);

            if (executorService != null) {
                executorService.shutdownNow();
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to shutdown ExecutorService");

            e.printStackTrace();
        }
    }
}