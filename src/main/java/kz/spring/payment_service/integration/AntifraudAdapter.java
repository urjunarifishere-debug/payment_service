package kz.spring.payment_service.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import kz.spring.payment_service.domain.Client;
import kz.spring.payment_service.exception.AntifraudServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/**
 * Антифрод-жүйесімен байланысатын адаптер.
 * Сыртқы жүйеге сұраныс жіберіп, клиенттің қауіпсіздігін тексереді.
 * Қателіктер орын алғанда Resilience4j арқылы қайта әрекеттену (Retry) және
 * ажыратқыш (CircuitBreaker) механизмдері қолданылады.
 */
@Component
public class AntifraudAdapter implements AntifraudGateway {

    private final RestClient client;

    public AntifraudAdapter(@Qualifier("antifraudClient") RestClient client) {
        this.client = client;
    }

    /**
     * Клиенттің антифрод-жүйесіндегі мәртебесін тексереді.
     *
     * @param clientId тексерілетін клиенттің бірегей идентификаторы
     * @return клиент туралы ақпарат қамтылған {@link Optional}, егер клиент табылмаса — бос Optional
     * @throws AntifraudServiceUnavailableException егер сыртқы жүйе жауап бермесе немесе қателік қайтарса
     */
    @Override
    @Retry(name = "antifraud")
    @CircuitBreaker(name = "antifraud", fallbackMethod = "unavailable")
    public Optional<Client> checkClient(String clientId) {
        try {
            ExternalClientDto dto = client.get()
                    .uri("/check/{id}", clientId)
                    .retrieve()
                    .body(ExternalClientDto.class);

            if (dto == null) return Optional.empty();

            String[] parts = dto.fullName().split(" ", 2);
            return Optional.of(new Client(clientId, parts[0], parts.length > 1 ? parts[1] : "", dto.score()));

        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    /**
     * CircuitBreaker іске қосылған кездегі қосалқы (fallback) әдіс.
     *
     * @param clientId сұраныс жасалған клиенттің ID-і
     * @param cause туындаған қателік
     * @throws AntifraudServiceUnavailableException әрқашан лақтырылады
     */
    private Optional<Client> unavailable(String clientId, Throwable cause) {
        throw new AntifraudServiceUnavailableException(cause);
    }
}