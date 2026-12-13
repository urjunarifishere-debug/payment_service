package kz.spring.payment_service.exception;

public class AntifraudServiceUnavailableException extends RuntimeException {
    public AntifraudServiceUnavailableException(Throwable cause) {
        super("Сервис антифрода недоступен", cause);
    }
}