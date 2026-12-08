package com.lab.order.repository;

import com.lab.order.model.OrderEntity;
import com.lab.order.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    List<OrderEntity> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    List<OrderEntity> findAllByOrderByCreatedAtDesc();
}
