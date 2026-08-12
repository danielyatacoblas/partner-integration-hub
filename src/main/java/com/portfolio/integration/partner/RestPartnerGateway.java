package com.portfolio.integration.partner;

import org.apache.camel.Exchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestPartnerGateway {
    private final RestClient client;
    public RestPartnerGateway(RestClient.Builder builder, @Value("${partners.rest.url}") String url) {
        this.client = builder.baseUrl(url).build();
    }

    public void dispatch(Exchange exchange) {
        var response = client.post().uri("/orders").contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(exchange.getMessage().getBody(String.class)).retrieve().body(RestReply.class);
        if (response == null) throw new IllegalStateException("REST partner returned an empty response");
        exchange.getMessage().setHeader("partnerReference", response.partnerReference());
    }

    public record RestReply(String partnerReference) { }
}
