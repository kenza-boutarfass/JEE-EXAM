# ADR-001: Modular monorepo architecture

## Status

Accepted for initial implementation.

## Context

The application must use a Jakarta EE core, an optional microservice
architecture, Docker, an identity provider and asynchronous messaging.

## Decision

- Keep a single Maven reactor in `main`.
- Place the Servlet/JSP portal under `frontend/portal-web`.
- Place Jakarta EE and microservice code under `backend/`.
- Use PostgreSQL per persistent application service.
- Use ActiveMQ Artemis for JMS and Keycloak for OIDC.
- Use DTOs at service boundaries and never expose JPA entities.
- Add the API Gateway and the remaining microservices after the core and data
  model are demonstrable.

## Consequences

The infrastructure starts independently from application modules. The final
deployment will require the application Dockerfiles and health endpoints.
