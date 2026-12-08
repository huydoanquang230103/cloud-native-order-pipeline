package com.lab.worker.consumer;

import com.lab.worker.event.OrderCreatedEvent;
import com.lab.worker.model.OrderEntity;
import com.lab.worker.model.OrderStatus;
import com.lab.worker.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class OrderWorkerListener {

    private static final Logger log = LoggerFactory.getLogger(OrderWorkerListener.class);
    private static final String IDEMPOTENCY_PREFIX = "idempotency:order:";
    private static final String STATUS_KEY_PREFIX = "order:status:";

    private final StringRedisTemplate redisTemplate;
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    public OrderWorkerListener(
            StringRedisTemplate redisTemplate,
            OrderRepository orderRepository,
            ObjectMapper objectMapper
    ) {
        this.redisTemplate = redisTemplate;
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic-order-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleOrderCreated(String payload) {
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        String idempotencyKey = IDEMPOTENCY_PREFIX + event.eventId();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(idempotencyKey, "PROCESSING", Duration.ofHours(24));

        if (Boolean.FALSE.equals(acquired)) {
            log.warn("[IDEMPOTENT SKIP] Duplicate eventId={} orderId={}", event.eventId(), event.orderId());
            return;
        }

        try {
            log.info("Processing orderId={} eventId={} customer={} amount={}",
                    event.orderId(), event.eventId(), event.customerName(), event.amount());

            updateStatus(event.orderId(), OrderStatus.PROCESSING);

            if (event.amount() == null || event.amount().compareTo(BigDecimal.ZERO) <= 0
                    || (event.customerName() != null && event.customerName().toUpperCase().contains("FAIL"))) {
                throw new IllegalStateException("Simulated business validation failure for order " + event.orderId());
            }

            // Simulate invoice/order processing
            updateStatus(event.orderId(), OrderStatus.COMPLETED);
            redisTemplate.opsForValue().set(idempotencyKey, "DONE", Duration.ofHours(24));
            log.info("Completed orderId={} eventId={}", event.orderId(), event.eventId());
        } catch (RuntimeException ex) {
            redisTemplate.delete(idempotencyKey);
            log.error("Error processing orderId={} eventId={}: {}", event.orderId(), event.eventId(), ex.getMessage());
            throw ex;
        }
    }

    @KafkaListener(topics = "${app.kafka.topic-order-created}.DLT", groupId = "order-dlt-group")
    public void handleOrderCreatedDlt(String payload) {
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        log.error("[DLT] Received failed eventId={} orderId={}. Marking order FAILED.",
                event.eventId(), event.orderId());
        updateStatus(event.orderId(), OrderStatus.FAILED);
    }

    private void updateStatus(java.util.UUID orderId, OrderStatus status) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found in DB: " + orderId));
        entity.setStatus(status);
        orderRepository.save(entity);
        redisTemplate.opsForValue().set(STATUS_KEY_PREFIX + orderId, status.name(), Duration.ofHours(1));
    }
}
