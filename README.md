<p align="center">
  <img src="docs/screenshots/dashboard-desktop.png" alt="Consola de integraciones PartnerHub" width="820">
</p>

<h1 align="center">Partner Integration Hub</h1>

<p align="center"><i>REST y SOAP detrás de un modelo canónico, con routing
Apache Camel, reintentos controlados y Dead Letter Queue observable.</i></p>

<p align="center">
  <a href="https://github.com/danielyatacoblas/partner-integration-hub/actions/workflows/ci.yml"><img src="https://github.com/danielyatacoblas/partner-integration-hub/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.5">
  <img src="https://img.shields.io/badge/Apache_Camel-4.14-E97826?logo=apache&logoColor=white" alt="Apache Camel">
  <img src="https://img.shields.io/badge/SOAP_+_REST-integración-65D5EF" alt="SOAP y REST">
  <img src="https://img.shields.io/badge/Artemis-DLQ-D22128?logo=apache&logoColor=white" alt="Artemis">
  <img src="https://img.shields.io/badge/pruebas-4_aprobadas-2EAD33" alt="4 pruebas">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-MIT-blue" alt="MIT"></a>
</p>

---

## Qué es

Integrar proveedores suele terminar en condicionales repartidos por el dominio:
uno espera SOAP, otro REST, cada uno usa nombres distintos y algunos responden
después de varios intentos. Esa lógica hace que cambiar un proveedor afecte a
todo el sistema.

**Partner Integration Hub concentra esa frontera.** Recibe un comando interno,
lo normaliza a un modelo canónico, lo coloca en Artemis y deja que Apache Camel
seleccione el adaptador SOAP o REST. Cada intento queda registrado; los errores
recuperables reintentan con backoff y los terminales llegan a una DLQ que puede
reprocesarse de forma controlada.

---

## Probar la consola sin proveedores

```bash
git clone https://github.com/danielyatacoblas/partner-integration-hub.git
cd partner-integration-hub/frontend
npm ci
npm run dev
```

Abrir `http://localhost:5178`. La consola usa solicitudes y proveedores
ficticios; muestra claramente el modo demostración si la API `8096` no está
iniciada.

---

## Funcionalidades

1. API REST interna con contrato versionado.
2. Canonical Data Model independiente de SOAP y REST.
3. Content-Based Router de Apache Camel.
4. Cola Artemis y consumidor concurrente.
5. Cliente y simulador SOAP JAX-WS con Apache CXF.
6. Adaptador y simulador REST con fallos reproducibles.
7. Retry exponencial y Dead Letter Queue.
8. Idempotencia por `external_id` y repositorio JDBC de Camel.
9. Tracking PostgreSQL, reproceso, Problem Details y Prometheus.

---

## Capturas

| Pantalla | Claro | Oscuro |
|---|---|---|
| Integration center | ![Integration center claro](docs/screenshots/01-integration-center-light.png) | ![Integration center oscuro](docs/screenshots/01-integration-center-dark.png) |
| Solicitudes | ![Solicitudes claras](docs/screenshots/02-solicitudes-light.png) | ![Solicitudes oscuras](docs/screenshots/02-solicitudes-dark.png) |
| Proveedores | ![Proveedores claro](docs/screenshots/03-proveedores-light.png) | ![Proveedores oscuro](docs/screenshots/03-proveedores-dark.png) |
| Dead letter queue | ![DLQ clara](docs/screenshots/04-dead-letter-queue-light.png) | ![DLQ oscura](docs/screenshots/04-dead-letter-queue-dark.png) |
| Reprocesos | ![Reprocesos claros](docs/screenshots/05-reprocesos-light.png) | ![Reprocesos oscuros](docs/screenshots/05-reprocesos-dark.png) |

<p align="center"><img src="docs/screenshots/dashboard-mobile.png" alt="PartnerHub móvil" width="230"></p>

---

## Arquitectura y routing

<p align="center">
  <img src="diagrams/rendered/architecture.svg" alt="Arquitectura PartnerHub" width="820">
</p>

<p align="center">
  <img src="diagrams/rendered/flow.svg" alt="Routing PartnerHub" width="820">
</p>

La explicación extendida está en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
y el contrato en [`openapi.yaml`](src/main/resources/contracts/openapi.yaml).

---

## Decisiones de diseño

- **Modelo canónico en el centro:** el dominio no conoce WSDL ni payloads de un
  proveedor.
- **JMS desacopla recepción y entrega:** aceptar una solicitud no exige que el
  partner esté disponible en ese instante.
- **Dos niveles de idempotencia:** el identificador externo evita solicitudes
  duplicadas y Camel evita reprocesar el mismo intercambio.
- **Retry solo para errores recuperables:** un fault de validación no consume
  intentos inútiles.
- **DLQ visible y reprocesable:** un mensaje fallido no desaparece ni se
  reinyecta sin auditoría.
- **Simuladores locales:** SOAP y REST pueden demostrarse sin servicios de
  terceros.

---

## Demo completa

Requiere Java 17, Docker y Node.js 24.

```bash
docker compose up -d --wait
./gradlew bootRun
```

La API escucha en `http://localhost:8096`; la consola de Artemis está en
`http://localhost:8161`.

```bash
curl -X POST http://localhost:8096/api/v1/integrations +  -H "Content-Type: application/json" +  -d '{"externalId":"ERP-1001","provider":"SOAP_LEGACY","sku":"SKU-42","quantity":2,"contactEmail":"ops@example.com","forceFailure":false}'
```

Cambiar `provider` por `REST_MODERN` recorre el otro adaptador.
`forceFailure:true` ejecuta los reintentos y termina en `partner.dlq`.
El WSDL se publica en
`http://localhost:8096/services/legacy-partner?wsdl`.

---

## API

| Método | Ruta | Uso |
|---|---|---|
| `POST` | `/api/v1/integrations` | Aceptar comando |
| `GET` | `/api/v1/integrations/{id}` | Tracking |
| `POST` | `/api/v1/integrations/{id}/reprocess` | Reprocesar DLQ |
| `POST` | `/simulators/rest/orders` | Partner REST local |
| `GET` | `/services/legacy-partner?wsdl` | Contrato SOAP |

---

## Pruebas, comandos y stack

```bash
./gradlew clean test bootJar --no-daemon
cd frontend && npm ci && npm test && npm run build
```

| Comando | Resultado |
|---|---|
| `docker compose up -d --wait` | PostgreSQL y Artemis |
| `./gradlew bootRun` | Hub, SOAP y REST simulados |
| `./gradlew clean test` | Dominio e idempotencia |
| `pwsh scripts/verify.ps1` | Verificación integral |

| Capa | Tecnología |
|---|---|
| Backend | Java 17, Spring Boot 3.5 |
| Integración | Apache Camel 4.14, Apache CXF |
| Protocolos | REST, SOAP/JAX-WS, JMS |
| Broker | ActiveMQ Artemis |
| Datos | PostgreSQL, Flyway, JDBC |
| Frontend | React 19, TypeScript 7, Vite 8 |
| Pruebas | JUnit, Spring Boot Test, Vitest |

---

## GitFlow

El gráfico reproduce el historial real hasta `v0.3.0`, incluido el hotfix de
CI, las ramas documentales, la preparación de releases, los tags y el merge back.

<p align="center">
  <img src="diagrams/rendered/gitflow.svg" alt="GitFlow PartnerHub" width="760">
</p>

`main` contiene releases; `develop` integra; `feature/*`, `docs/*`,
`fix/*`, `hotfix/*` y `release/*` preservan cambios aislados. Se usan
merges `--no-ff`, tags y Conventional Commits.

---

## Estructura

```text
partner-integration-hub/
├── src/main/java/              # API, Camel, SOAP, REST y tracking
├── src/main/resources/
│   ├── contracts/openapi.yaml  # Contrato REST
│   └── db/migration/           # Flyway
├── src/test/                   # Reglas del comando
├── frontend/                   # Consola de integración
├── docs/                       # Arquitectura e índice
├── diagrams/                   # Arquitectura, routing y GitFlow
├── scripts/                    # Verificación y diagramas
├── Dockerfile
└── compose.yaml                # PostgreSQL y Artemis
```

---

## Autor

[Daniel Yataco Blas](https://github.com/danielyatacoblas) — autor principal
del diseño, implementación, pruebas y documentación.

## Licencia

[MIT](LICENSE) · Daniel Yataco Blas
