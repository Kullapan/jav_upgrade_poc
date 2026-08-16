package com.example.orderms.mapper;

import com.example.orderms.domain.OrderEntity;
import com.example.orderms.dto.CreateOrderRequest;
import com.example.orderms.dto.OrderResponse;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-08-16T11:05:12+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.14 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderEntity toEntity(CreateOrderRequest request) {
        if ( request == null ) {
            return null;
        }

        OrderEntity.OrderEntityBuilder orderEntity = OrderEntity.builder();

        orderEntity.customerName( request.getCustomerName() );
        orderEntity.customerEmail( request.getCustomerEmail() );
        orderEntity.totalAmount( request.getTotalAmount() );
        orderEntity.metadata( request.getMetadata() );

        return orderEntity.build();
    }

    @Override
    public OrderResponse toResponse(OrderEntity entity) {
        if ( entity == null ) {
            return null;
        }

        OrderResponse.OrderResponseBuilder orderResponse = OrderResponse.builder();

        orderResponse.id( entity.getId() );
        orderResponse.customerName( entity.getCustomerName() );
        orderResponse.customerEmail( entity.getCustomerEmail() );
        orderResponse.totalAmount( entity.getTotalAmount() );
        orderResponse.status( entity.getStatus() );
        orderResponse.metadata( entity.getMetadata() );
        orderResponse.paymentTransactionId( entity.getPaymentTransactionId() );
        orderResponse.createdAt( entity.getCreatedAt() );

        return orderResponse.build();
    }

    @Override
    public List<OrderResponse> toResponseList(List<OrderEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<OrderResponse> list = new ArrayList<OrderResponse>( entities.size() );
        for ( OrderEntity orderEntity : entities ) {
            list.add( toResponse( orderEntity ) );
        }

        return list;
    }
}
