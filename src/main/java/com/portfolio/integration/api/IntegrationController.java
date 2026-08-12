package com.portfolio.integration.api;

import com.portfolio.integration.domain.IntegrationCommand;
import com.portfolio.integration.domain.IntegrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/integrations")
public class IntegrationController {
    private final IntegrationService service;
    public IntegrationController(IntegrationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Object submit(@Valid @RequestBody IntegrationCommand command) { return service.submit(command); }

    @GetMapping("/{id}")
    Object find(@PathVariable UUID id) { return service.find(id); }

    @PostMapping("/{id}/reprocess")
    @ResponseStatus(HttpStatus.ACCEPTED)
    Object retry(@PathVariable UUID id, @Valid @RequestBody IntegrationCommand corrected) {
        return service.retry(id, corrected);
    }
}
