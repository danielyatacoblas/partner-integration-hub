package com.portfolio.integration.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.portfolio.integration.partner.RestPartnerGateway.RestReply;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/simulators/rest")
public class RestPartnerSimulatorController {
    @PostMapping("/orders")
    RestReply order(@RequestBody JsonNode order) {
        if (order.path("forceFailure").asBoolean()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated REST outage");
        }
        return new RestReply("REST-" + UUID.nameUUIDFromBytes(order.toString().getBytes(StandardCharsets.UTF_8)));
    }
}
