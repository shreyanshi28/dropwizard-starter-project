package org.example.messaging;

public interface RabbitMqMessageHandler<T> {

    String queueName();

    Class<T> payloadType();

    void handle(T message);
}