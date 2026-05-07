package com.smartshop.dto;

import com.smartshop.model.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull
    private Long orderId;
    @NotNull
    private PaymentMethod method;

    // Credit card fields (required when method = CREDIT_CARD)
    private String cardNumber;
    private String cardHolderName;
    private String expiryDate;
    private String cvv;
}
