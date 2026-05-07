package com.smartshop.controller;

import com.smartshop.dto.OrderRequest;
import com.smartshop.dto.OrderResponse;
import com.smartshop.dto.TrackingResponse;
import com.smartshop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(userDetails.getUsername(), request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> getMyOrders(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.getMyOrders(userDetails.getUsername()));
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<TrackingResponse> trackByNumber(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(orderService.trackOrder(trackingNumber));
    }

    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<TrackingResponse> trackById(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.trackOrderById(orderId, userDetails.getUsername()));
    }
}
