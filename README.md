# BankCore

BankCore is a distributed banking exam project for JEE 2026. It follows the
ENSAM Meknes / Universite Privee de Fes specification and uses Jakarta EE 10,
Java 21, Docker, PostgreSQL, ActiveMQ Artemis and Keycloak.

## Repository layout

- `frontend/portal-web`: Servlet/JSP/JSTL portal
- `backend/bankcore-core`: Jakarta EE core
- `backend/notification-service`: JMS notification microservice
- `infra/`: Docker and platform configuration
- `docs/`: architecture decisions and technical documentation
- `scripts/`: local data and operations scripts
- `.github/workflows/`: CI and release workflows

## Local prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop or Docker Engine

## Start local infrastructure

```bash
copy .env.example .env
docker compose up -d
docker compose ps
```

PostgreSQL, ActiveMQ Artemis and Keycloak are infrastructure-only skeleton
services. Application modules have not been implemented until their roadmap
steps are marked and validated.

## Build status

The repository currently requires JDK 21. Verify the configured runtime before
building:

```bash
java -version
mvn -version
mvn verify
```
