package kz.spring.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * Төлем туралы ақпаратты клиентке қайтаратын DTO (API-дің 1-нұсқасы).
 *
 * @param id         төлемнің бірегей идентификаторы
 * @param clientName клиенттің аты-жөні (біріктірілген түрде)
 * @param amount     төлем сомасы
 * @param status     төлемнің ағымдағы мәртебесі (PENDING, SUCCESS, т.б.)
 */
@Schema(description = "Төлем туралы мәлімет (v1 нұсқасы)")
public record PaymentResponseV1(
        @Schema(description = "Төлемнің бірегей идентификаторы", example = "1")
        Long id,

        @Schema(description = "Клиенттің аты-жөні (біріктірілген)", example = "Айгерим Кельдиярова")
        String clientName,

        @Schema(description = "Төлем сомасы", example = "5000.00")
        BigDecimal amount,

        @Schema(description = "Төлем мәртебесі", example = "SUCCESS")
        String status
) {}