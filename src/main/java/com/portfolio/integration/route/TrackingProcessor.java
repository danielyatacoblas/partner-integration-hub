package com.portfolio.integration.route;

import com.portfolio.integration.domain.TrackingRepository;
import org.apache.camel.Exchange;
import org.springframework.stereotype.Component;

@Component
public class TrackingProcessor {
    private final TrackingRepository repository;

    public TrackingProcessor(TrackingRepository repository) { this.repository = repository; }

    public void processing(Exchange exchange) {
        repository.markProcessing(externalId(exchange));
    }

    public void completed(Exchange exchange, String reference) {
        repository.markCompleted(externalId(exchange), reference);
    }

    public void redelivered(Exchange exchange) {
        repository.markRetry(externalId(exchange));
    }

    public void failed(Exchange exchange) {
        var failure = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
        repository.markFailed(externalId(exchange), failure == null ? "Retries exhausted" : failure.getMessage());
    }

    private static String externalId(Exchange exchange) {
        return exchange.getMessage().getHeader("externalId", String.class);
    }
}
