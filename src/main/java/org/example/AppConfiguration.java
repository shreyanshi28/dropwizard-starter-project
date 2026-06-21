package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import org.example.config.AerospikeConfig;
import org.example.config.DatabaseConfig;
import org.example.config.RabbitMqConfig;

public class AppConfiguration extends Configuration {

    @JsonProperty
    private String applicationName;

    @JsonProperty
    private DatabaseConfig database;

    @JsonProperty
    private RabbitMqConfig rabbitmq;

    @JsonProperty
    private AerospikeConfig aerospike;


    public String getApplicationName() {
        return applicationName;
    }

    public DatabaseConfig getDatabase() {
        return database;
    }

    public RabbitMqConfig getRabbitmq() {
        return rabbitmq;
    }

    public AerospikeConfig getAerospike() {
        return aerospike;
    }
}