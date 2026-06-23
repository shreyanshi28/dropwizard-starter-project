package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import lombok.Data;
import lombok.Getter;
import org.example.config.AerospikeConfig;
import org.example.config.DatabaseConfig;

@Getter
public class AppConfiguration extends Configuration {

    @JsonProperty
    private String applicationName;

    @JsonProperty
    private DatabaseConfig database;


    @JsonProperty
    private AerospikeConfig aerospike;
}