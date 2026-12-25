# LedgerCore

A simulated double-entry accounting ledger built with Spring Boot, written as a way to
practice building a "real" backend: multi-tenant auth, an actual posting engine with
row locking, idempotent APIs, an outbox pattern for messaging, and a reconciliation job.

It does not touch real banks, payment processors, or money. Everything is local and
educational.

Try the [live demo](https://ledgercore-ten.vercel.app). It simulates the ledger in your
browser with a sample company, so nothing is sent to a server.

![The overview: debit and credit as two columns of equal height](docs/overview.png)

The two columns are the debit and the credit side of the same company. They always have the
same height, because the ledger refuses a transaction whose sides differ.

![Posting a transaction: 100.00 is still missing on the credit side](docs/post.png)

## Stack

- Java 21 / Spring Boot 4.2
- PostgreSQL + Flyway
- Spring Data JPA, Spring Security (JWT), Bean Validation
- RabbitMQ (transactional outbox), Redis (caching + rate limiting)
- MapStruct, Lombok, springdoc-openapi
- React 19, TypeScript 7, Vite 8, Tailwind CSS 4, Base UI, TanStack Query and Router, Zod, Motion
- JUnit, Vitest, Playwright, Docker, GitHub Actions, Trivy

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

The web app lives in `frontend/` and follows the same idea: every feature (`transactions`,
`accounts`, `balance`, `checks`, `history`) has its own folder, and `shared/` holds the
building blocks they have in common. Spring Boot serves the built files, so the whole
product is one container.

## Running it

With Docker:

```bash
docker compose --profile app up --build --wait
python3 scripts/demo.py
```

The script creates a sample company, Caspian Coffee, with three months of transactions and
prints the email and password for http://localhost:8080.

For development you need Java 21, Maven and Node 24:

```bash
docker compose up --wait
mvn spring-boot:run

cd frontend
npm ci
npm run dev
```

`.env.example` lists the settings. Set your own JWT secrets before you run it anywhere else.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/readyz`
- Metrics: `http://localhost:8081/actuator/prometheus`, on a separate port that Compose does not publish

`scripts/smoke-test.sh` walks through register, login, tenant, accounts, a transaction and
its reversal with curl.

`npm run build:demo` builds a version without a server: `src/demo` keeps a small ledger in
the browser. There you can damage a balance and watch a check find it.

## Tests

```bash
docker compose up --wait
mvn test

cd frontend
npm run check
npm test
npm run build
npm run e2e
```

The API tests run against the real PostgreSQL, Redis and RabbitMQ. Among other things they
post in both directions in parallel, repeat a request with the same key, and change a balance
behind the ledger's back to see that a check finds it.

## Known limitations

- Reconciliation compares running totals against recalculated entries, not a
  point-in-time balance for an arbitrary historical date.
- The web app shows the accounts in the base currency of the company. The API accepts others.
