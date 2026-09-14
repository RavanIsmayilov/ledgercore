create table audit_events (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid references tenants(id) on delete cascade,
    actor_id uuid references users(id),
    action varchar(100) not null,
    entity_type varchar(60) not null,
    entity_id uuid,
    correlation_id varchar(100),
    metadata jsonb,
    created_at timestamptz not null default now()
);
create index ix_audit_events_tenant_created on audit_events(tenant_id, created_at desc);
create index ix_audit_events_entity on audit_events(entity_type, entity_id);

create or replace function reject_audit_event_mutation() returns trigger as $$
begin
    raise exception 'audit_events rows are immutable and cannot be updated or deleted';
end;
$$ language plpgsql;

create trigger trg_audit_events_immutable
    before update or delete on audit_events
    for each row execute function reject_audit_event_mutation();

create table outbox_events (
    event_id uuid primary key default gen_random_uuid(),
    aggregate_type varchar(60) not null,
    aggregate_id uuid not null,
    tenant_id uuid not null references tenants(id) on delete cascade,
    event_type varchar(60) not null check (event_type in (
        'TRANSACTION_POSTED', 'TRANSACTION_REVERSED', 'ACCOUNT_FROZEN', 'ACCOUNT_CLOSED',
        'RECONCILIATION_COMPLETED', 'RECONCILIATION_DISCREPANCY_FOUND')),
    payload jsonb not null,
    schema_version int not null default 1,
    correlation_id varchar(100),
    occurred_at timestamptz not null default now(),
    published_at timestamptz,
    attempts int not null default 0,
    last_error text
);
create index ix_outbox_events_unpublished on outbox_events(occurred_at) where published_at is null;
create index ix_outbox_events_tenant on outbox_events(tenant_id);
