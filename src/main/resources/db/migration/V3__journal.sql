create table journal_transactions (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references tenants(id) on delete cascade,
    reference varchar(24) not null,
    external_reference varchar(255),
    idempotency_key varchar(200),
    description varchar(240),
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'POSTED', 'REVERSED', 'FAILED')),
    effective_at timestamptz not null,
    posted_at timestamptz,
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, reference)
);
create index ix_journal_transactions_tenant_status on journal_transactions(tenant_id, status);
create index ix_journal_transactions_tenant_effective on journal_transactions(tenant_id, effective_at);
create index ix_journal_transactions_reference on journal_transactions(tenant_id, reference);

create table journal_entries (
    id uuid primary key default gen_random_uuid(),
    transaction_id uuid not null references journal_transactions(id) on delete cascade,
    account_id uuid not null references ledger_accounts(id),
    direction varchar(10) not null check (direction in ('DEBIT', 'CREDIT')),
    amount numeric(19,4) not null check (amount > 0),
    currency varchar(3) not null,
    description varchar(240),
    created_at timestamptz not null default now()
);
create index ix_journal_entries_transaction on journal_entries(transaction_id);
create index ix_journal_entries_account_created on journal_entries(account_id, created_at desc);

create table reversals (
    id uuid primary key default gen_random_uuid(),
    original_transaction_id uuid not null references journal_transactions(id),
    reversal_transaction_id uuid not null references journal_transactions(id),
    reason varchar(500) not null,
    actor_id uuid not null references users(id),
    created_at timestamptz not null default now(),
    unique (original_transaction_id)
);

create or replace function reject_journal_entry_mutation() returns trigger as $$
begin
    raise exception 'journal_entries rows are immutable and cannot be updated or deleted';
end;
$$ language plpgsql;

create trigger trg_journal_entries_no_update
    before update or delete on journal_entries
    for each row execute function reject_journal_entry_mutation();

create or replace function reject_posted_transaction_mutation() returns trigger as $$
begin
    if tg_op = 'DELETE' then
        if old.status in ('POSTED', 'REVERSED') then
            raise exception 'posted or reversed transactions cannot be deleted';
        end if;
        return old;
    end if;

    if old.status = 'POSTED' then
        if new.status not in ('POSTED', 'REVERSED') then
            raise exception 'a posted transaction can only transition to REVERSED';
        end if;
        if new.reference <> old.reference or new.tenant_id <> old.tenant_id
            or new.effective_at <> old.effective_at then
            raise exception 'immutable fields of a posted transaction cannot change';
        end if;
    end if;
    return new;
end;
$$ language plpgsql;

create trigger trg_journal_transactions_immutable
    before update or delete on journal_transactions
    for each row execute function reject_posted_transaction_mutation();
