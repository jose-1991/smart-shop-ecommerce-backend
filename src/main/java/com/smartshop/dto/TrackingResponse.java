package com.smartshop.dto;

import com.smartshop.model.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingResponse {
    private Long orderId;
    private String trackingNumber;
    private OrderStatus currentStatus;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime createdAt;
    private String shippingAddress;
    private String shippingCity;
    private String shippingCountry;
    private BigDecimal totalAmount;
    private List<TrackingEvent> events;
    private List<OrderItemDTO> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrackingEvent {
        private OrderStatus status;
        private String description;
        private LocalDateTime timestamp;
        private boolean completed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDTO {
        private String productName;
        private String imageUrl;
        private Integer quantity;
        private BigDecimal price;
    }
}
