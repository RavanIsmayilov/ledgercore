create table idempotency_records (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references tenants(id) on delete cascade,
    operation varchar(60) not null,
    idempotency_key varchar(200) not null,
    request_hash varchar(64) not null,
    status varchar(20) not null default 'IN_PROGRESS' check (status in ('IN_PROGRESS', 'COMPLETED')),
    response_body jsonb,
    response_status int,
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    completed_at timestamptz,
    unique (tenant_id, operation, idempotency_key)
);
