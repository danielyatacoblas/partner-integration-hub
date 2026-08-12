# Arquitectura de integración

```text
REST interno → tracking PostgreSQL → Camel → Artemis partner.requests
                                           │
                                  Content-Based Router
                                  ├─ SOAP_LEGACY → Apache CXF/JAX-WS
                                  └─ REST_MODERN → REST/JSON
                                           │
                  éxito → COMPLETED         └─ retry exponencial → partner.dlq + FAILED
```

El contrato interno usa un Canonical Data Model y no expone tipos del WSDL ni del proveedor REST. `externalId` es único en PostgreSQL y el consumidor Camel añade una segunda barrera idempotente persistente. Los reintentos conservan el mensaje original; agotados, se actualiza tracking y se mueve a DLQ.

Los simuladores viven en el mismo proceso solo para que la demo sea autónoma. Cambiar sus URLs por proveedores reales no altera la ruta ni el modelo canónico.
