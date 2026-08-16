package com.example.orderms.repository;

import com.example.orderms.domain.OrderEntity;
import com.example.orderms.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Breaking Point 5: Custom JPQL queries with string concatenation / legacy join semantics
 * that may trigger strict semantic validation in Hibernate 6 / Spring Boot 3.
 */
@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @Query("SELECT o FROM OrderEntity o WHERE (:status IS NULL OR o.status = :status) AND (:email IS NULL OR o.customerEmail LIKE CONCAT('%', :email, '%'))")
    List<OrderEntity> searchOrders(@Param("status") OrderStatus status, @Param("email") String email);

    List<OrderEntity> findByStatus(OrderStatus status);
}
