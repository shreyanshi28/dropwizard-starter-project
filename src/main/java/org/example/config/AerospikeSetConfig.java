package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AerospikeSetConfig {

    @JsonProperty
    private String namespace;

    @JsonProperty
    private String setName;

    @JsonProperty
    private int ttlSeconds;

    public String getNamespace() {
        return namespace;
    }

    public String getSetName() {
        return setName;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }
}