package kz.spring.payment_service.web;

public record PaymentResponse(long orderId, String status) {
}
