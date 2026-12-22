package com.example.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {
    public OrderConsumer() {
        System.out.println("OrderConsumer Bean Created!");
    }

    @KafkaListener(topics = "orders", groupId = "order-group")
    public void receiveOrder(String message) {

        System.out.println("Message received: " + message);
    }
}