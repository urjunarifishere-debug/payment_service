package kz.spring.payment_service.web;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/payments")
public class PaymentController {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@Valid @RequestBody PaymentRequest request) {
        String status = request.amount() > 10_000 ? "DECLINED" : "PAID";
        return new PaymentResponse(request.orderId(), status);
    }
}