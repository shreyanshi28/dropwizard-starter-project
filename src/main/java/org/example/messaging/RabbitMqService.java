package org.example.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class RabbitMqService implements AutoCloseable {

    private final ObjectMapper objectMapper;

    private final Connection connection;

    private final Channel channel;

    public RabbitMqService(
            String host,
            int port,
            String user,
            String password,
            ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;

        try {

            ConnectionFactory factory =
                    new ConnectionFactory();

            factory.setHost(host);
            factory.setPort(port);
            factory.setUsername(user);
            factory.setPassword(password);

            connection =
                    factory.newConnection();

            channel =
                    connection.createChannel();

        } catch (IOException | TimeoutException e) {

            throw new RuntimeException(
                    "Failed to connect to RabbitMQ",
                    e);
        }
    }

    public void publish(
            String queue,
            Object payload) {

        try {

            declareQueue(queue);

            String json =
                    objectMapper.writeValueAsString(
                            payload);

            channel.basicPublish(
                    "",
                    queue,
                    null,
                    json.getBytes(
                            StandardCharsets.UTF_8));

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed publishing message",
                    e);
        }
    }

    public void startConsumers(
            List<RabbitMqMessageHandler<?>> handlers) {

        handlers.forEach(
                this::registerConsumer);
    }

    private <T> void registerConsumer(
            RabbitMqMessageHandler<T> handler) {

        try {

            declareQueue(
                    handler.queueName());

            channel.basicConsume(
                    handler.queueName(),
                    true,
                    new DefaultConsumer(channel) {

                        @Override
                        public void handleDelivery(
                                String consumerTag,
                                Envelope envelope,
                                AMQP.BasicProperties properties,
                                byte[] body)
                                throws IOException {

                            try {

                                String json =
                                        new String(
                                                body,
                                                StandardCharsets.UTF_8);

                                T message =
                                        objectMapper.readValue(
                                                json,
                                                handler.payloadType());

                                handler.handle(
                                        message);

                            } catch (Exception e) {

                                System.err.println(
                                        "Consumer failure for queue "
                                                + handler.queueName());

                                e.printStackTrace();
                            }
                        }
                    });

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed starting consumer",
                    e);
        }
    }

    private void declareQueue(
            String queue)
            throws IOException {

        channel.queueDeclare(
                queue,
                true,
                false,
                false,
                null);
    }

    @Override
    public void close() {

        try {

            if (channel != null &&
                    channel.isOpen()) {

                channel.close();
            }

        } catch (Exception ignored) {
        }

        try {

            if (connection != null &&
                    connection.isOpen()) {

                connection.close();
            }

        } catch (Exception ignored) {
        }
    }
}