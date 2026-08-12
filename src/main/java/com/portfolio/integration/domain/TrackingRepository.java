package com.portfolio.integration.domain;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TrackingRepository {
    private final JdbcTemplate jdbc;

    public TrackingRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Submission create(IntegrationCommand command, String payload) {
        var id = UUID.randomUUID();
        try {
            jdbc.update("""
                    INSERT INTO integration_request(id, external_id, provider, payload, status)
                    VALUES (?, ?, ?, ?::jsonb, 'QUEUED')
                    """, id, command.externalId(), command.provider().name(), payload);
            return new Submission(id, command.externalId(), "QUEUED", false);
        } catch (DuplicateKeyException duplicate) {
            var existing = findByExternalId(command.externalId()).orElseThrow();
            return new Submission(existing.id(), existing.externalId(), existing.status(), true);
        }
    }

    public void markProcessing(String externalId) {
        jdbc.update("UPDATE integration_request SET status='PROCESSING', attempts=attempts+1, updated_at=now(), error_message=NULL WHERE external_id=?",
                externalId);
    }

    public void markRetry(String externalId) {
        jdbc.update("UPDATE integration_request SET attempts=attempts+1, updated_at=now() WHERE external_id=?", externalId);
    }

    public void markCompleted(String externalId, String reference) {
        jdbc.update("UPDATE integration_request SET status='COMPLETED', partner_reference=?, updated_at=now() WHERE external_id=?",
                reference, externalId);
    }

    public void markFailed(String externalId, String error) {
        jdbc.update("UPDATE integration_request SET status='FAILED', error_message=?, updated_at=now() WHERE external_id=?",
                abbreviate(error), externalId);
    }

    public Optional<TrackedRequest> find(UUID id) {
        return jdbc.query("SELECT id, external_id, provider, payload::text, status, attempts, partner_reference, error_message, created_at, updated_at FROM integration_request WHERE id=?",
                (rs, row) -> map(rs), id).stream().findFirst();
    }

    public Optional<TrackedRequest> findByExternalId(String externalId) {
        return jdbc.query("SELECT id, external_id, provider, payload::text, status, attempts, partner_reference, error_message, created_at, updated_at FROM integration_request WHERE external_id=?",
                (rs, row) -> map(rs), externalId).stream().findFirst();
    }

    public TrackedRequest prepareRetry(UUID id, IntegrationCommand corrected, String payload) {
        var request = find(id).orElseThrow(() -> new RequestNotFoundException(id));
        if (!"FAILED".equals(request.status())) throw new IllegalStateException("Only FAILED requests can be retried");
        if (!request.externalId().equals(corrected.externalId())) {
            throw new IllegalArgumentException("externalId cannot change during reprocessing");
        }
        jdbc.update("UPDATE integration_request SET provider=?, payload=?::jsonb, status='QUEUED', error_message=NULL, updated_at=now() WHERE id=?",
                corrected.provider().name(), payload, id);
        return find(id).orElseThrow();
    }

    private static TrackedRequest map(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new TrackedRequest((UUID) rs.getObject(1), rs.getString(2), Provider.valueOf(rs.getString(3)),
                rs.getString(4), rs.getString(5), rs.getInt(6), rs.getString(7), rs.getString(8),
                rs.getTimestamp(9).toInstant(), rs.getTimestamp(10).toInstant());
    }

    private static String abbreviate(String error) {
        var safe = error == null ? "Partner invocation failed" : error;
        return safe.substring(0, Math.min(1_000, safe.length()));
    }

    public record Submission(UUID id, String externalId, String status, boolean duplicate) { }
    public record TrackedRequest(UUID id, String externalId, Provider provider, String payload, String status,
                                 int attempts, String partnerReference, String errorMessage,
                                 Instant createdAt, Instant updatedAt) { }

    public static final class RequestNotFoundException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public RequestNotFoundException(UUID id) { super("Integration request not found: " + id); }
    }
}
