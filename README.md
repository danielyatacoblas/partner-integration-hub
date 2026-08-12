# Partner Integration Hub

## Objetivo del proyecto

Demostrar integración empresarial desacoplada entre sistemas REST y SOAP
mediante Java 17, Spring Boot, Apache Camel, Artemis y un modelo canónico. La
consola React hace visibles el routing, los reintentos, el tracking y la DLQ.

## Evidencia visual

![Consola de integraciones PartnerHub](docs/screenshots/dashboard-desktop.png)

| Arquitectura | Flujo funcional | GitFlow |
|---|---|---|
| ![Arquitectura](diagrams/rendered/architecture.svg) | ![Flujo](diagrams/rendered/flow.svg) | ![GitFlow](diagrams/rendered/gitflow.svg) |

Disponible también la [vista móvil](docs/screenshots/dashboard-mobile.png).

## Consola web

```bash
cd frontend
npm ci
npm run dev
```

La UI abre en `http://localhost:5178` y enruta la API hacia
`http://localhost:8096`.

Hub empresarial con Java 17, Spring Boot, Apache Camel, ActiveMQ Artemis, PostgreSQL y Apache CXF. Normaliza solicitudes internas y las entrega a proveedores SOAP o REST sin acoplar el dominio a sus contratos.

## Lo que demuestra

- Content-Based Router de Camel y Canonical Data Model.
- Cola Artemis, consumidor concurrente, retry exponencial y Dead Letter Queue.
- Cliente y simulador SOAP JAX-WS reales con Apache CXF; WSDL disponible en ejecución.
- Proveedor REST simulado, timeouts y errores reproducibles.
- Idempotencia en dos niveles: `external_id` único y repositorio JDBC de Camel.
- Tracking PostgreSQL, reproceso controlado, Problem Details y métricas Prometheus.
- OpenAPI versionado en `src/main/resources/contracts/openapi.yaml`.

## Ejecutar

```bash
docker compose up -d --wait
./gradlew bootRun
```

Enviar una solicitud SOAP:

```bash
curl -X POST http://localhost:8096/api/v1/integrations \
  -H 'Content-Type: application/json' \
  -d '{"externalId":"ERP-1001","provider":"SOAP_LEGACY","sku":"SKU-42","quantity":2,"contactEmail":"ops@example.com","forceFailure":false}'
```

Consulta el `id` devuelto en `GET /api/v1/integrations/{id}`. Para REST cambia `provider` por `REST_MODERN`. Con `forceFailure:true` se ejecutan tres intentos y el mensaje termina en `partner.dlq`. Para corregirlo, invoca `POST /api/v1/integrations/{id}/reprocess` enviando el comando completo con el mismo `externalId` y `forceFailure:false`.

El WSDL generado está en `http://localhost:8096/services/legacy-partner?wsdl` y la consola Artemis en `http://localhost:8161`.

Más decisiones en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
