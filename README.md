# LedgerCore

A simulated double-entry accounting ledger built with Spring Boot, written as a way to
practice building a "real" backend: multi-tenant auth, an actual posting engine with
row locking, idempotent APIs, an outbox pattern for messaging, and a reconciliation job.

It does not touch real banks, payment processors, or money. Everything is local and
educational.

## Stack

- Java 21 / Spring Boot 3.3
- PostgreSQL + Flyway
- Spring Data JPA, Spring Security (JWT), Bean Validation
- RabbitMQ (transactional outbox), Redis (caching + rate limiting)
- MapStruct, Lombok, springdoc-openapi

## Why I built it this way

Double-entry bookkeeping has some nice invariants to enforce: every transaction needs
balanced debits and credits, posted transactions can't be edited, and a correction has
to be a new reversing transaction rather than a mutation. I wanted to enforce those both
in the application layer and at the database level (Postgres triggers block updates/
deletes on posted transactions and journal entries directly), so a bug in the Java code
can't silently corrupt the ledger.

The posting flow itself:
1. Validate the journal is balanced per currency, before touching the database.
2. Lock the accounts involved, always in the same UUID order, to avoid deadlocks when
   multiple transactions touch overlapping accounts concurrently.
3. Re-check account status/currency after the lock is held (state can change between
   the first check and acquiring the lock).
4. Write the transaction + entries, bump account totals, write an audit row and an
   outbox event — all in one DB transaction.

Reversals reuse the same posting path with the debits/credits swapped, so they get the
exact same validation and locking guarantees as a normal post.

Idempotency keys are enforced with a DB unique constraint (tenant + operation + key),
not an in-memory cache — so it actually survives multiple app instances and concurrent
duplicate requests only ever create one transaction.

## Structure

Feature-based packages instead of a strict layered/hexagonal split — each module
(`auth`, `tenant`, `account`, `ledger`, `transaction`, `idempotency`, `reconciliation`,
`outbox`, `audit`, `reporting`) owns its own model/repository/service/web/dto slice.
Controllers never touch repositories directly, and JPA entities never leave the service
layer.

Roles (`OWNER`, `ADMIN`, `OPERATOR`, `AUDITOR`, `VIEWER`) are checked per-tenant via a
`@tenantSecurity` bean used in `@PreAuthorize`, so tenant isolation is enforced in one
place instead of being re-implemented in every controller.

## Running it locally

You'll need Postgres, RabbitMQ and Redis running, plus Java 21 (not newer — Lombok's
annotation processor isn't guaranteed to work on brand-new JDKs yet).

```bash
cp .env.example .env
# fill in real values, especially the JWT secrets

export $(grep -v '^#' .env | xargs)
mvn clean package
mvn spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`
Health check: `http://localhost:8080/actuator/health`

There's also `scripts/smoke-test.sh` which walks through register → login → create
tenant → create accounts → post a transaction → reverse it, using curl.

## Known limitations

- No tests yet.
- The outbox publisher assumes a single app instance (no row-level "skip locked" for
  horizontal scaling).
- Reconciliation compares running totals against recalculated entries, not a
  point-in-time balance for an arbitrary historical date.
