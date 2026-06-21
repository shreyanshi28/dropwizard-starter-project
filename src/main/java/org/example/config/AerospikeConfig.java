package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class AerospikeConfig {

    @JsonProperty
    private String host;

    @JsonProperty
    private int port;

    @JsonProperty
    private Map<String, AerospikeSetConfig> sets;

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public Map<String, AerospikeSetConfig> getSets() {
        return sets;
    }
}