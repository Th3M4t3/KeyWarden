# KeyWarden

A credential proxy that lets apps and AI agents use API keys without ever seeing them.

Instead of keeping API keys in `.env` files, where they can be leaked or stolen, you store them encrypted in KeyWarden. Apps send their requests through the proxy, which checks permissions, adds the real key, forwards the call, and records who used it, when, and from where.

KeyWarden is also a security home lab: I attack each layer (application, auth, database, Docker, Kubernetes), then document the findings, fixes, and regression tests.

**Planned stack:** Java, Spring Boot, PostgreSQL, Keycloak, Kafka, Docker, Kubernetes

> **Status:** early development. This is a learning project, so do not store real credentials in it.

## What works today

- `POST /proxy` makes a `GET` call to an `https` URL and returns the status, content type, body and duration
- Input validation, timeouts and clear error responses
- A simple test page, and Docker Compose to run everything

Everything below is planned.

## Core ideas

These make KeyWarden what it is.

**Proxy**
- Support all common HTTP methods, headers and request bodies
- Pass requests straight through at `/proxy/{keyId}/**`, so an app only has to change its base URL and key
- Stream responses, which AI APIs rely on
- Handle many slow calls at once without running out of threads

**Keys and tokens**
- Store API keys encrypted, with the master key kept outside the database
- Lock each key to its allowed host
- Give each app or installation its own token: limited, expiring and revocable without replacing the real key

**Protection in two lanes**

| | Fast lane, before the call | Slow lane, after the call |
|---|---|---|
| Purpose | Clear yes or no | Look for suspicious behaviour |
| Examples | Token validity, revocation, blocklist, rate limits | Sudden spikes, unusual countries, new endpoints |
| How | In-memory cache | Events processed in the background |

The slow lane never delays a call. When it finds misuse, it adds the token to the blocklist, and the fast lane stops the next call. A few bad calls may get through first, so customers can mark risky endpoints for strict checks.

**Usage log**
- Record which token called what, when, from where, and how it went

## Nice to have

**Setup by AI agents**
- An MCP server, so a coding agent can set up KeyWarden for its user
- The agent never sees the real key: a person enters it on a KeyWarden page and approves the limits
- Agents can tighten security on their own, but only a person can loosen it

**Dashboard**
- A simple view with presets for popular APIs, current usage, warnings and a revoke button
- A detailed view for developers who want full control

**Smarter detection**
- Flag Tor and possible VPN traffic, and let each customer choose whether to block it
- Fraud scoring based on how each token is normally used

## Open questions

- How quickly must a revoked token stop working everywhere?
- If a security check is unavailable, should calls be allowed or blocked?
- If the background queue is full, which events may be dropped, and which never?
- How long should IP addresses be kept, since they are personal data under GDPR?
