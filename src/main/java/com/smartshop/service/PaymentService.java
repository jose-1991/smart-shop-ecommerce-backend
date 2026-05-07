package com.smartshop.service;

import com.smartshop.dto.PaymentRequest;
import com.smartshop.model.Order;
import com.smartshop.model.Payment;
import com.smartshop.model.enums.OrderStatus;
import com.smartshop.model.enums.PaymentMethod;
import com.smartshop.model.enums.PaymentStatus;
import com.smartshop.repository.OrderRepository;
import com.smartshop.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        if (order.getPayment() != null) {
            throw new RuntimeException("Este pedido ya tiene un pago registrado");
        }

        Payment.PaymentBuilder builder = Payment.builder()
                .order(order)
                .method(request.getMethod())
                .amount(order.getTotalAmount())
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        if (request.getMethod() == PaymentMethod.CREDIT_CARD) {
            builder = processCreditCard(builder, request);
        } else if (request.getMethod() == PaymentMethod.QR_CODE) {
            builder = processQRCode(builder, order);
        }

        Payment payment = paymentRepository.save(builder.build());

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            order.setStatus(OrderStatus.CONFIRMED);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
        }

        return payment;
    }

    private Payment.PaymentBuilder processCreditCard(Payment.PaymentBuilder builder, PaymentRequest request) {
        // Simulated card validation
        if (request.getCardNumber() == null || request.getCardNumber().length() < 16) {
            return builder.status(PaymentStatus.FAILED);
        }
        String lastFour = request.getCardNumber().substring(request.getCardNumber().length() - 4);
        return builder
                .status(PaymentStatus.COMPLETED)
                .cardLastFour(lastFour)
                .processedAt(LocalDateTime.now());
    }

    private Payment.PaymentBuilder processQRCode(Payment.PaymentBuilder builder, Order order) {
        // Generate QR code URL (using public QR API for demo)
        String qrData = String.format("SMARTSHOP|ORDER:%d|AMOUNT:%.2f|TXN:%s",
                order.getId(), order.getTotalAmount(),
                UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=" +
                qrData.replace("|", "%7C").replace(":", "%3A");

        return builder
                .status(PaymentStatus.PENDING)
                .qrCode(qrUrl);
    }

    @Transactional
    public Payment confirmQRPayment(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setProcessedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        return payment;
    }
}
