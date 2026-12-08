package com.lab.order.controller;

import com.lab.order.dto.OrderResponse;
import com.lab.order.model.OrderStatus;
import com.lab.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @RequestParam("customerName") String customerName,
            @RequestParam("amount") BigDecimal amount,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        return orderService.createOrder(customerName, amount, file);
    }

    @GetMapping
    public List<OrderResponse> listOrders(@RequestParam(value = "status", required = false) OrderStatus status) {
        return orderService.listOrders(status);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable("id") UUID id) {
        return orderService.getOrder(id);
    }

    @PostMapping("/{id}/republish")
    public Map<String, String> republish(
            @PathVariable("id") UUID id,
            @RequestParam("eventId") UUID eventId
    ) {
        orderService.republishOrderCreated(id, eventId);
        return Map.of("status", "republished", "orderId", id.toString(), "eventId", eventId.toString());
    }
}
