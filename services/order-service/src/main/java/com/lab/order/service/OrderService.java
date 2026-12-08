package com.lab.order.service;

import com.lab.order.dto.OrderResponse;
import com.lab.order.event.OrderCreatedEvent;
import com.lab.order.model.OrderEntity;
import com.lab.order.model.OrderStatus;
import com.lab.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final String STATUS_KEY_PREFIX = "order:status:";

    private final OrderRepository orderRepository;
    private final S3Client s3Client;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final String bucket;
    private final String topicOrderCreated;

    public OrderService(
            OrderRepository orderRepository,
            S3Client s3Client,
            KafkaTemplate<String, String> kafkaTemplate,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${app.aws.bucket}") String bucket,
            @Value("${app.kafka.topic-order-created}") String topicOrderCreated
    ) {
        this.orderRepository = orderRepository;
        this.s3Client = s3Client;
        this.kafkaTemplate = kafkaTemplate;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.bucket = bucket;
        this.topicOrderCreated = topicOrderCreated;
    }

    public OrderResponse createOrder(String customerName, BigDecimal amount, MultipartFile file) {
        UUID orderId = UUID.randomUUID();
        String attachmentKey = null;

        if (file != null && !file.isEmpty()) {
            attachmentKey = uploadToS3(orderId, file);
        }

        OrderEntity entity = new OrderEntity(orderId, customerName, amount, attachmentKey, OrderStatus.PENDING);
        orderRepository.save(entity);

        redisTemplate.opsForValue().set(STATUS_KEY_PREFIX + orderId, OrderStatus.PENDING.name(), Duration.ofHours(1));

        UUID eventId = UUID.randomUUID();
        publishOrderCreated(eventId, entity);

        return OrderResponse.from(entity);
    }

    public void republishOrderCreated(UUID orderId, UUID eventId) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        publishOrderCreated(eventId, entity);
    }

    public List<OrderResponse> listOrders(OrderStatus status) {
        List<OrderEntity> entities = (status == null)
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByStatusOrderByCreatedAtDesc(status);

        return entities.stream().map(e -> {
            String cachedStatus = redisTemplate.opsForValue().get(STATUS_KEY_PREFIX + e.getId());
            OrderStatus effectiveStatus = e.getStatus();
            if (cachedStatus != null) {
                try {
                    effectiveStatus = OrderStatus.valueOf(cachedStatus);
                } catch (IllegalArgumentException ignored) {
                }
            }
            return new OrderResponse(
                    e.getId(),
                    e.getCustomerName(),
                    e.getAmount(),
                    e.getAttachmentKey(),
                    effectiveStatus,
                    e.getCreatedAt(),
                    e.getUpdatedAt()
            );
        }).toList();
    }

    public OrderResponse getOrder(UUID orderId) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        return OrderResponse.from(entity);
    }

    private String uploadToS3(UUID orderId, MultipartFile file) {
        String safeName = (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank())
                ? "attachment.bin"
                : file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        String key = "orders/" + orderId + "/" + safeName;

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));
            log.info("Uploaded attachment to S3: s3://{}/{}", bucket, key);
            return key;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }
    }

    private void publishOrderCreated(UUID eventId, OrderEntity entity) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                eventId,
                entity.getId(),
                entity.getCustomerName(),
                entity.getAmount(),
                entity.getAttachmentKey(),
                entity.getCreatedAt()
        );
        String payload = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(topicOrderCreated, entity.getId().toString(), payload);
        log.info("Published OrderCreatedEvent eventId={} orderId={} to topic={}",
                eventId, entity.getId(), topicOrderCreated);
    }
}
