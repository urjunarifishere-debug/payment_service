package kz.spring.payment_service.exception;

public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(Long id) {
        super("Платеж " + id + " не найден");
    }
}