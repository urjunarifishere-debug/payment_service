package kz.spring.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Төлем туралы ақпаратты клиентке қайтаратын DTO (API-дің 2-нұсқасы).
 *
 * @param id          төлемнің бірегей идентификаторы
 * @param firstName   клиенттің аты
 * @param lastName    клиенттің тегі
 * @param amount      төлем сомасы
 * @param status      төлемнің ағымдағы мәртебесі
 * @param paymentDate төлем жасалған уақыт
 */
@Schema(description = "Төлем туралы мәлімет (v2 нұсқасы)")
public record PaymentResponseV2(
        @Schema(description = "Төлемнің бірегей идентификаторы", example = "1")
        Long id,

        @Schema(description = "Клиенттің аты", example = "Айгерим")
        String firstName,

        @Schema(description = "Клиенттің тегі", example = "Кельдиярова")
        String lastName,

        @Schema(description = "Төлем сомасы", example = "5000.00")
        BigDecimal amount,

        @Schema(description = "Төлем мәртебесі", example = "SUCCESS")
        String status,

        @Schema(description = "Төлем жасалған уақыт", example = "2026-12-10T14:30:00")
        LocalDateTime paymentDate
) {}