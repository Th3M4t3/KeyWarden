# KeyWarden

A credential proxy that lets apps and AI agents use API keys without ever seeing them.

Instead of keeping API keys in `.env` files, where they can be leaked or stolen, you store them encrypted in KeyWarden. Apps send their requests through the proxy, which checks permissions, adds the real key, forwards the call, and records who used it, when, and from where.

KeyWarden is also a security home lab: I attack each layer (application, auth, database, Docker, Kubernetes), then document the findings, fixes, and regression tests.

**Planned stack:** Java, Spring Boot, PostgreSQL, Keycloak, Kafka, Docker, Kubernetes

> **Status:** early development. This is a learning project, so do not store real credentials in it.