package com.portfolio.integration.partner;

import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@WebService(endpointInterface = "com.portfolio.integration.partner.LegacyPartnerPort",
        targetNamespace = "https://portfolio.local/legacy-partner/v1", serviceName = "LegacyPartnerService")
public class LegacyPartnerSimulator implements LegacyPartnerPort {
    @Override
    public String dispatchOrder(String canonicalOrderJson) {
        if (canonicalOrderJson.contains("\"forceFailure\":true")) {
            throw new IllegalStateException("Simulated SOAP Fault: partner unavailable");
        }
        return "SOAP-" + UUID.nameUUIDFromBytes(canonicalOrderJson.getBytes(StandardCharsets.UTF_8));
    }
}
