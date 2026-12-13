package kz.spring.payment_service.exception;

public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String reason) {
        super("Платеж отклонен: " + reason);
    }
}