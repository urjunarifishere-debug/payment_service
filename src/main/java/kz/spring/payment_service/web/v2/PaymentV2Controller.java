package kz.spring.payment_service.web.v2;
import kz.spring.payment_service.dto.PaymentResponseV2;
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
@RequestMapping("/api/v2/payments")
@Tag(name="Төлемдер v2")
public class PaymentV2Controller {
    private final PaymentService service;
    public PaymentV2Controller(PaymentService service) { this.service=service; }
    @GetMapping("/{id}")
    
    @Operation(summary="Төлемді ID бойынша алу", deprecated=false)
    public PaymentResponseV2 getPayment(@PathVariable long id, Authentication auth) { return PaymentMapper.toV2(service.get(id,auth)); }
    @GetMapping
    
    @Operation(summary="Төлемдер тізімі", deprecated=false)
    public List<PaymentResponseV2> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication auth) {
        if(page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return service.list(auth,page,size).stream().map(PaymentMapper::toV2).toList();
    }
    
    public record CreateRequest(@NotBlank String firstName,@NotBlank String lastName,@NotNull @Positive BigDecimal amount) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponseV2 create(@Valid @RequestBody CreateRequest req, Authentication auth) {
        return PaymentMapper.toV2(service.create(req.firstName(),req.lastName(),req.amount(),auth));
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }

}
