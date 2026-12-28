package com.training.orders;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public record OrderRequest(String orderId, String customerId, double amount) {}

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    @PostMapping
    public ResponseEntity<String> submitOrder(@RequestBody OrderRequest request) {
        String payload = String.format(
            "{\"orderId\":\"%s\",\"customerId\":\"%s\",\"amount\":%.2f}",
            request.orderId(), request.customerId(), request.amount()
        );
        // Partition key = customerId ensures ordering per customer & avoids hot partitions
        kafkaTemplate.send("orders.v1", request.customerId(), payload);
        return ResponseEntity.accepted().body("Order queued: " + request.orderId());
    }
}
