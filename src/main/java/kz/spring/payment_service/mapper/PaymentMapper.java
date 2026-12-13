package kz.spring.payment_service.mapper;

import kz.spring.payment_service.domain.Payment;
import kz.spring.payment_service.dto.PaymentResponseV1;
import kz.spring.payment_service.dto.PaymentResponseV2;

public final class PaymentMapper {
    private PaymentMapper() {}

    public static PaymentResponseV1 toV1(Payment p) {
        return new PaymentResponseV1(p.id(), p.clientName(),
                p.amount(), p.status().name());
    }

    public static PaymentResponseV2 toV2(Payment p) {
        return new PaymentResponseV2(p.id(), p.firstName(), p.lastName(),
                p.amount(), p.status().name(), p.paymentDate());
    }
}