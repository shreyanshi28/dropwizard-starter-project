package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RabbitMqConfig {

    @JsonProperty
    private String host;

    @JsonProperty
    private int port;

    @JsonProperty
    private String user;

    @JsonProperty
    private String password;

}