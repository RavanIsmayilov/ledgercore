create table reconciliation_runs (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references tenants(id) on delete cascade,
    period_start date not null,
    period_end date not null,
    status varchar(20) not null default 'RUNNING' check (status in ('RUNNING', 'COMPLETED', 'FAILED')),
    expected_total numeric(19,4) not null default 0,
    actual_total numeric(19,4) not null default 0,
    difference numeric(19,4) not null default 0,
    started_at timestamptz not null default now(),
    completed_at timestamptz
);
create index ix_reconciliation_runs_tenant on reconciliation_runs(tenant_id, started_at desc);

create unique index ux_reconciliation_runs_active on reconciliation_runs(tenant_id) where status = 'RUNNING';

create table reconciliation_discrepancies (
    id uuid primary key default gen_random_uuid(),
    reconciliation_run_id uuid not null references reconciliation_runs(id) on delete cascade,
    account_id uuid not null references ledger_accounts(id),
    expected_debit numeric(19,4) not null,
    expected_credit numeric(19,4) not null,
    actual_debit numeric(19,4) not null,
    actual_credit numeric(19,4) not null,
    difference numeric(19,4) not null,
    created_at timestamptz not null default now()
);
create index ix_reconciliation_discrepancies_run on reconciliation_discrepancies(reconciliation_run_id);
