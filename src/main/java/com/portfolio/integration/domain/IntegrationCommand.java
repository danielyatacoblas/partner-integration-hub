package com.portfolio.integration.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IntegrationCommand(
        @NotBlank @Size(max=80) String externalId,
        @NotNull Provider provider,
        @NotBlank @Size(max=60) String sku,
        @Min(1) int quantity,
        @NotBlank @Email String contactEmail,
        boolean forceFailure) { }
