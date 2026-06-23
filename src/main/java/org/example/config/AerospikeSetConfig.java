package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AerospikeSetConfig {

    @JsonProperty
    private String namespace;

    @JsonProperty
    private String setName;

    @JsonProperty
    private int ttlSeconds;

}