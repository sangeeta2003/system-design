package com.example.kafka.controller;

import com.example.kafka.producer.OrderProducer;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderProducer orderProducer;

    public OrderController(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }

    @PostMapping("/send")
    public String sendOrder(@RequestParam String message) {

        orderProducer.sendOrder(message);

        return "Order sent to Kafka successfully!";
    }
}