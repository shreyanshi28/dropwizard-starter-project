package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class AerospikeConfig {

    @JsonProperty
    private String host;

    @JsonProperty
    private int port;

    @JsonProperty
    private Map<String, AerospikeSetConfig> sets;

}