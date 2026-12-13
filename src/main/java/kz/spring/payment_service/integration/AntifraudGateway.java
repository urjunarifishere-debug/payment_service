package kz.spring.payment_service.integration;

import kz.spring.payment_service.domain.Client;
import java.util.Optional;

public interface AntifraudGateway {
    Optional<Client> checkClient(String clientId);
}