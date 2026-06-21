package org.example.storage;

import com.aerospike.client.*;
import com.aerospike.client.Record;
import com.aerospike.client.policy.WritePolicy;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.config.AerospikeConfig;
import org.example.config.AerospikeSetConfig;

public class AerospikeCommands
        implements AutoCloseable {

    private static final String DATA_BIN =
            "data";

    private final AerospikeClient client;

    private final AerospikeConfig config;

    private final ObjectMapper objectMapper;

    public AerospikeCommands(
            AerospikeConfig config,
            ObjectMapper objectMapper) {

        this.config = config;
        this.objectMapper = objectMapper;

        this.client =
                new AerospikeClient(
                        config.getHost(),
                        config.getPort());
    }

    public <T> void put(
            String setKey,
            String recordKey,
            T value) {

        try {

            AerospikeSetConfig setConfig =
                    getSetConfig(setKey);

            WritePolicy policy =
                    new WritePolicy();

            policy.expiration =
                    setConfig.getTtlSeconds();

            String json =
                    objectMapper.writeValueAsString(
                            value);

            Key key =
                    new Key(
                            setConfig.getNamespace(),
                            setConfig.getSetName(),
                            recordKey);

            client.put(
                    policy,
                    key,
                    new Bin(DATA_BIN, json));

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to write record",
                    e);
        }
    }

    public <T> T get(
            String setKey,
            String recordKey,
            Class<T> clazz) {

        try {

            AerospikeSetConfig setConfig =
                    getSetConfig(setKey);

            Key key =
                    new Key(
                            setConfig.getNamespace(),
                            setConfig.getSetName(),
                            recordKey);

            Record record =
                    client.get(
                            null,
                            key);

            if (record == null) {
                return null;
            }

            String json =
                    record.getString(DATA_BIN);

            return objectMapper.readValue(
                    json,
                    clazz);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed reading record",
                    e);
        }
    }

    public void delete(
            String setKey,
            String recordKey) {

        AerospikeSetConfig setConfig =
                getSetConfig(setKey);

        Key key =
                new Key(
                        setConfig.getNamespace(),
                        setConfig.getSetName(),
                        recordKey);

        client.delete(
                null,
                key);
    }

    private AerospikeSetConfig getSetConfig(
            String setKey) {

        AerospikeSetConfig config =
                this.config
                        .getSets()
                        .get(setKey);

        if (config == null) {

            throw new IllegalArgumentException(
                    "Unknown aerospike set: "
                            + setKey);
        }

        return config;
    }

    @Override
    public void close() {

        if (client != null) {
            client.close();
        }
    }
}