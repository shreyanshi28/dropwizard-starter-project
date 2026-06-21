package org.example.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DatabaseConfig {

    @JsonProperty
    private String url;

    @JsonProperty
    private String user;

    @JsonProperty
    private String password;

    @JsonProperty
    private int maxPoolSize = 10;

    @JsonProperty
    private int minIdle = 2;

    @JsonProperty
    private long connectionTimeoutMs = 30000;

    @JsonProperty
    private long idleTimeoutMs = 600000;

    @JsonProperty
    private long maxLifetimeMs = 1800000;

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public int getMinIdle() {
        return minIdle;
    }

    public long getConnectionTimeoutMs() {
        return connectionTimeoutMs;
    }

    public long getIdleTimeoutMs() {
        return idleTimeoutMs;
    }

    public long getMaxLifetimeMs() {
        return maxLifetimeMs;
    }
}