package com.smartshop.controller;

import com.smartshop.dto.PaymentRequest;
import com.smartshop.model.Payment;
import com.smartshop.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<Payment> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.processPayment(request));
    }

    @PostMapping("/confirm-qr/{orderId}")
    public ResponseEntity<Payment> confirmQR(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.confirmQRPayment(orderId));
    }
}
