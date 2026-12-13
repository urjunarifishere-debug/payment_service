package kz.spring.payment_service.domain;

public record Client(String id, String firstName, String lastName, int riskScore) {
}