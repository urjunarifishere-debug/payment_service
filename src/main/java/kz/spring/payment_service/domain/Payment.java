package kz.spring.payment_service.domain;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/** Expand: keep the legacy full name, alongside the split fields. */
public record Payment(Long id, String firstName, String lastName, BigDecimal amount,
                      PaymentStatus status, LocalDateTime paymentDate, String clientName, String owner) {
    public Payment { clientName = (firstName + " " + lastName).strip(); }
    public static Payment migrate(Long id, String fullName, BigDecimal amount, PaymentStatus status, LocalDateTime date, String owner) {
        String[] names = fullName.strip().split("\\s+", 2);
        return new Payment(id, names[0], names.length == 2 ? names[1] : "", amount, status, date, fullName, owner);
    }
}
