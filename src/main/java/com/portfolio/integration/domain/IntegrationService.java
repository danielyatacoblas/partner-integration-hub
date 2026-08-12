package com.portfolio.integration.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class IntegrationService {
    private final TrackingRepository repository;
    private final ProducerTemplate producer;
    private final ObjectMapper objectMapper;

    public IntegrationService(TrackingRepository repository, ProducerTemplate producer, ObjectMapper objectMapper) {
        this.repository = repository;
        this.producer = producer;
        this.objectMapper = objectMapper;
    }

    public TrackingRepository.Submission submit(IntegrationCommand command) {
        var payload = json(command);
        var submission = repository.create(command, payload);
        if (!submission.duplicate()) enqueue(command.externalId(), command.provider(), payload);
        return submission;
    }

    public TrackingRepository.TrackedRequest find(UUID id) {
        return repository.find(id).orElseThrow(() -> new TrackingRepository.RequestNotFoundException(id));
    }

    public TrackingRepository.TrackedRequest retry(UUID id, IntegrationCommand corrected) {
        var request = repository.prepareRetry(id, corrected, json(corrected));
        enqueue(request.externalId(), request.provider(), request.payload());
        return request;
    }

    private void enqueue(String externalId, Provider provider, String payload) {
        producer.sendBodyAndHeaders("direct:enqueue", payload,
                Map.of("externalId", externalId, "provider", provider.name()));
    }

    private String json(IntegrationCommand command) {
        try { return objectMapper.writeValueAsString(command); }
        catch (JsonProcessingException exception) { throw new IllegalArgumentException("Invalid canonical payload", exception); }
    }
}
