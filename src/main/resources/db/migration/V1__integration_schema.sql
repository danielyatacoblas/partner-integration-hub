CREATE TABLE integration_request (
    id UUID PRIMARY KEY,
    external_id VARCHAR(80) NOT NULL UNIQUE,
    provider VARCHAR(30) NOT NULL CHECK (provider IN ('SOAP_LEGACY','REST_MODERN')),
    payload JSONB NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('QUEUED','PROCESSING','COMPLETED','FAILED')),
    attempts INTEGER NOT NULL DEFAULT 0,
    partner_reference VARCHAR(100),
    error_message VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_integration_status_updated ON integration_request(status, updated_at);

CREATE TABLE CAMEL_MESSAGEPROCESSED (
    processorName VARCHAR(255) NOT NULL,
    messageId VARCHAR(100) NOT NULL,
    createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_camel_messageprocessed PRIMARY KEY (processorName, messageId)
);
