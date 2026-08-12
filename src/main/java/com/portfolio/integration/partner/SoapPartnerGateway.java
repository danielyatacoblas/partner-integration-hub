package com.portfolio.integration.partner;

import org.apache.camel.Exchange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class SoapPartnerGateway {
    private final LegacyPartnerPort client;
    public SoapPartnerGateway(@Qualifier("legacyPartnerClient") LegacyPartnerPort client) { this.client = client; }

    public void dispatch(Exchange exchange) {
        var reference = client.dispatchOrder(exchange.getMessage().getBody(String.class));
        exchange.getMessage().setHeader("partnerReference", reference);
    }
}
