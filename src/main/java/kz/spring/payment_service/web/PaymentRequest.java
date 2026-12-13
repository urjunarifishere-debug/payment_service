package kz.spring.payment_service.web;

import jakarta.validation.constraints.Min;

public record PaymentRequest(long orderId, @Min(1) int amount) {
}
