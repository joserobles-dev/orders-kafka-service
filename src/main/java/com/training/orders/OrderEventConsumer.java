package com.training.orders;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @RetryableTopic(
        attempts = "3",
        backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )
    @KafkaListener(topics = "orders.v1", groupId = "orders-workers")
    public void onOrderEvent(@Nullable String payload) {
        if (payload == null) {
            log.warn("Received tombstone (null payload), skipping.");
            return;
        }
        if (payload.contains("POISON_PILL")) {
            throw new IllegalArgumentException("Simulated Poison Pill failure: " + payload);
        }
        log.info("Processed order event cleanly: {}", payload);
    }

    @DltHandler
    public void onDeadLetter(@Nullable String payload, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Isolated Poison Pill in DLQ [{}]: {}", topic, payload);
    }
}
