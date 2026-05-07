package com.smartshop.service;

import com.smartshop.dto.OrderRequest;
import com.smartshop.dto.OrderResponse;
import com.smartshop.dto.TrackingResponse;
import com.smartshop.model.*;
import com.smartshop.model.enums.OrderStatus;
import com.smartshop.repository.OrderRepository;
import com.smartshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional
    public OrderResponse createOrder(String userEmail, OrderRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .trackingNumber("SS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .shippingAddress(request.getShippingAddress())
                .shippingCity(request.getShippingCity())
                .shippingCountry(request.getShippingCountry())
                .estimatedDelivery(LocalDateTime.now().plusDays(5))
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productService.findEntityById(itemReq.getProductId());
            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para: " + product.getName());
            }
            product.setStock(product.getStock() - itemReq.getQuantity());

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();
            order.getItems().add(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }
        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    public List<OrderResponse> getMyOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public TrackingResponse trackOrder(String trackingNumber) {
        Order order = orderRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con número: " + trackingNumber));
        return buildTracking(order);
    }

    public TrackingResponse trackOrderById(Long orderId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        return buildTracking(order);
    }

    private TrackingResponse buildTracking(Order order) {
        List<TrackingResponse.TrackingEvent> events = buildEvents(order.getStatus(), order.getCreatedAt());

        List<TrackingResponse.OrderItemDTO> items = order.getItems().stream()
                .map(i -> TrackingResponse.OrderItemDTO.builder()
                        .productName(i.getProduct().getName())
                        .imageUrl(i.getProduct().getImageUrl())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        return TrackingResponse.builder()
                .orderId(order.getId())
                .trackingNumber(order.getTrackingNumber())
                .currentStatus(order.getStatus())
                .estimatedDelivery(order.getEstimatedDelivery())
                .createdAt(order.getCreatedAt())
                .shippingAddress(order.getShippingAddress())
                .shippingCity(order.getShippingCity())
                .shippingCountry(order.getShippingCountry())
                .totalAmount(order.getTotalAmount())
                .events(events)
                .items(items)
                .build();
    }

    private List<TrackingResponse.TrackingEvent> buildEvents(OrderStatus currentStatus, LocalDateTime createdAt) {
        OrderStatus[] flow = {
            OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PROCESSING,
            OrderStatus.SHIPPED, OrderStatus.IN_TRANSIT, OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED
        };
        String[] descriptions = {
            "Pedido recibido y en espera de confirmación",
            "Pedido confirmado y en preparación",
            "Preparando tu pedido en el almacén",
            "Pedido enviado con el transportista",
            "En tránsito hacia tu ciudad",
            "El repartidor está en camino",
            "Pedido entregado exitosamente"
        };

        List<TrackingResponse.TrackingEvent> events = new ArrayList<>();
        int currentIdx = java.util.Arrays.asList(flow).indexOf(currentStatus);
        if (currentIdx == -1) currentIdx = 0;

        for (int i = 0; i < flow.length; i++) {
            events.add(TrackingResponse.TrackingEvent.builder()
                    .status(flow[i])
                    .description(descriptions[i])
                    .timestamp(i <= currentIdx ? createdAt.plusHours(i * 8L) : null)
                    .completed(i <= currentIdx)
                    .build());
        }
        return events;
    }

    private OrderResponse toResponse(Order order) {
        List<TrackingResponse.OrderItemDTO> items = order.getItems().stream()
                .map(i -> TrackingResponse.OrderItemDTO.builder()
                        .productName(i.getProduct().getName())
                        .imageUrl(i.getProduct().getImageUrl())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .trackingNumber(order.getTrackingNumber())
                .shippingAddress(order.getShippingAddress())
                .shippingCity(order.getShippingCity())
                .shippingCountry(order.getShippingCountry())
                .estimatedDelivery(order.getEstimatedDelivery())
                .createdAt(order.getCreatedAt())
                .items(items)
                .paymentMethod(order.getPayment() != null ? order.getPayment().getMethod() : null)
                .paymentStatus(order.getPayment() != null ? order.getPayment().getStatus() : null)
                .qrCode(order.getPayment() != null ? order.getPayment().getQrCode() : null)
                .build();
    }
}
