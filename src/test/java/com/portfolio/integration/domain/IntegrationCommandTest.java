package com.portfolio.integration.domain;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IntegrationCommandTest {
    private final jakarta.validation.Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsCanonicalCommand() {
        var command = new IntegrationCommand("ERP-100", Provider.SOAP_LEGACY, "SKU-1", 2, "ops@example.com", false);
        assertThat(validator.validate(command)).isEmpty();
    }

    @Test
    void rejectsInvalidQuantityAndEmail() {
        var command = new IntegrationCommand("ERP-100", Provider.REST_MODERN, "SKU-1", 0, "invalid", false);
        assertThat(validator.validate(command)).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("quantity", "contactEmail");
    }
}
