package com.portfolio.integration.route;

import com.portfolio.integration.partner.RestPartnerGateway;
import com.portfolio.integration.partner.SoapPartnerGateway;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.spi.IdempotentRepository;
import org.springframework.stereotype.Component;

@Component
public class PartnerRoute extends RouteBuilder {
    private final IdempotentRepository idempotentRepository;
    private final TrackingProcessor trackingProcessor;
    private final SoapPartnerGateway soapGateway;
    private final RestPartnerGateway restGateway;

    public PartnerRoute(IdempotentRepository idempotentRepository, TrackingProcessor trackingProcessor,
                        SoapPartnerGateway soapGateway, RestPartnerGateway restGateway) {
        this.idempotentRepository = idempotentRepository;
        this.trackingProcessor = trackingProcessor;
        this.soapGateway = soapGateway;
        this.restGateway = restGateway;
    }

    @Override
    public void configure() {
        errorHandler(deadLetterChannel("jms:queue:partner.dlq?disableReplyTo=true")
                .useOriginalMessage()
                .maximumRedeliveries(2)
                .redeliveryDelay(250)
                .backOffMultiplier(2.0)
                .onRedelivery(trackingProcessor::redelivered)
                .onPrepareFailure(trackingProcessor::failed));

        from("direct:enqueue").routeId("enqueue-request")
                .to("jms:queue:partner.requests?disableReplyTo=true");

        from("jms:queue:partner.requests?concurrentConsumers=2").routeId("dispatch-partner")
                .idempotentConsumer(header("externalId"), idempotentRepository)
                    .eager(true).skipDuplicate(true).removeOnFailure(true)
                .process(trackingProcessor::processing)
                .choice()
                    .when(header("provider").isEqualTo("SOAP_LEGACY"))
                        .bean(soapGateway, "dispatch")
                    .when(header("provider").isEqualTo("REST_MODERN"))
                        .bean(restGateway, "dispatch")
                    .otherwise()
                        .throwException(new IllegalArgumentException("Unsupported provider"))
                .end()
                .process(exchange -> {
                    var reference = exchange.getMessage().getHeader("partnerReference", String.class);
                    trackingProcessor.completed(exchange, reference);
                    exchange.getMessage().removeHeaders("*", "externalId", "provider");
                });

        from("direct:batch").routeId("split-batch")
                .split(body()).streaming().stopOnException()
                .to("direct:enqueue")
                .end()
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(202));
    }
}
