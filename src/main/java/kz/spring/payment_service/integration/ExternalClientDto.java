package kz.spring.payment_service.integration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalClientDto(String fullName, int score) {}