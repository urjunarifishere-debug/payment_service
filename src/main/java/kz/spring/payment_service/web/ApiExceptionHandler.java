package kz.spring.payment_service.web;

import kz.spring.payment_service.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail handleNotFound(PaymentNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Платеж не найден");
        pd.setType(URI.create("https://payment.example/errors/payment-not-found"));
        pd.setProperty("code", "PAYMENT_NOT_FOUND");
        return pd;
    }

    @ExceptionHandler(PaymentFailedException.class)
    public ProblemDetail handleConflict(PaymentFailedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED, ex.getMessage());
        pd.setTitle("Ошибка платежа");
        pd.setType(URI.create("https://payment.example/errors/payment-failed"));
        pd.setProperty("code", "PAYMENT_FAILED");
        return pd;
    }

    @ExceptionHandler(AntifraudServiceUnavailableException.class)
    public ProblemDetail handleUnavailable(AntifraudServiceUnavailableException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        pd.setTitle("Внешний сервис недоступен");
        pd.setType(URI.create("https://payment.example/errors/antifraud-unavailable"));
        pd.setProperty("code", "ANTIFRAUD_UNAVAILABLE");
        return pd;
    }
}