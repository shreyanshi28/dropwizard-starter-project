package org.example.messaging.actor;
import org.example.messaging.Queues;
import org.example.messaging.RabbitMqMessageHandler;

public class OrderCreatedActor
        implements RabbitMqMessageHandler<OrderCreatedMessage> {

    @Override
    public String queueName() {

        return Queues.ORDER_CREATED;
    }

    @Override
    public Class<OrderCreatedMessage> payloadType() {

        return OrderCreatedMessage.class;
    }

    @Override
    public void handle(
            OrderCreatedMessage event) {
        System.out.println(
                "Processing order "
                        + event.getOrderId());
    }
}