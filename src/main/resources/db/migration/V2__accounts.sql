create table ledger_accounts (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references tenants(id) on delete cascade,
    code varchar(20) not null,
    name varchar(120) not null,
    type varchar(20) not null check (type in ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
    currency varchar(3) not null,
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'FROZEN', 'CLOSED')),
    current_debit numeric(19,4) not null default 0 check (current_debit >= 0),
    current_credit numeric(19,4) not null default 0 check (current_credit >= 0),
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, code)
);
create index ix_ledger_accounts_tenant on ledger_accounts(tenant_id);
create index ix_ledger_accounts_tenant_status on ledger_accounts(tenant_id, status);
