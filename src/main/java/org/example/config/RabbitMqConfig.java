package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RabbitMqConfig {

    @JsonProperty
    private String host;

    @JsonProperty
    private int port;

    @JsonProperty
    private String user;

    @JsonProperty
    private String password;

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}