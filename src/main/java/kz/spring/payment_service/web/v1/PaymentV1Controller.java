package kz.spring.payment_service.web.v1;
import kz.spring.payment_service.dto.PaymentResponseV1;
import kz.spring.payment_service.mapper.PaymentMapper;
import kz.spring.payment_service.service.PaymentService;
import java.util.List;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="basicAuth")
@RestController
@RequestMapping("/api/v1/payments")
@Tag(name="Төлемдер v1")
public class PaymentV1Controller {
    private final PaymentService service;
    public PaymentV1Controller(PaymentService service) { this.service=service; }
    @GetMapping("/{id}")
    @Deprecated
    @Operation(summary="Төлемді ID бойынша алу", deprecated=true)
    public PaymentResponseV1 getPayment(@PathVariable long id, Authentication auth) { return PaymentMapper.toV1(service.get(id,auth)); }
    @GetMapping
    @Deprecated
    @Operation(summary="Төлемдер тізімі", deprecated=true)
    public List<PaymentResponseV1> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication auth) {
        if(page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return service.list(auth,page,size).stream().map(PaymentMapper::toV1).toList();
    }
    
}
