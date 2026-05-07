package com.smartshop.dto;

import com.smartshop.model.enums.OrderStatus;
import com.smartshop.model.enums.PaymentMethod;
import com.smartshop.model.enums.PaymentStatus;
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
public class OrderResponse {
    private Long id;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String trackingNumber;
    private String shippingAddress;
    private String shippingCity;
    private String shippingCountry;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime createdAt;
    private List<TrackingResponse.OrderItemDTO> items;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String qrCode;
}
