package com.example.orderms.mapper;

import com.example.orderms.domain.OrderEntity;
import com.example.orderms.dto.CreateOrderRequest;
import com.example.orderms.dto.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paymentTransactionId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    OrderEntity toEntity(CreateOrderRequest request);

    OrderResponse toResponse(OrderEntity entity);

    List<OrderResponse> toResponseList(List<OrderEntity> entities);
}
