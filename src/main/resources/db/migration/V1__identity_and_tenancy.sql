create extension if not exists pgcrypto;

create table users (
    id uuid primary key default gen_random_uuid(),
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    full_name varchar(120) not null,
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'DISABLED')),
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table refresh_tokens (
    id uuid primary key,
    user_id uuid not null references users(id) on delete cascade,
    token_hash varchar(64) not null unique,
    expires_at timestamptz not null,
    revoked_at timestamptz,
    replaced_by_token_id uuid,
    created_at timestamptz not null default now()
);
create index ix_refresh_tokens_user on refresh_tokens(user_id);

create table tenants (
    id uuid primary key default gen_random_uuid(),
    name varchar(120) not null,
    slug varchar(60) not null unique,
    base_currency varchar(3) not null,
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'SUSPENDED')),
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table memberships (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references tenants(id) on delete cascade,
    user_id uuid not null references users(id) on delete cascade,
    role varchar(20) not null check (role in ('OWNER', 'ADMIN', 'OPERATOR', 'AUDITOR', 'VIEWER')),
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, user_id)
);
create index ix_memberships_user on memberships(user_id);
create index ix_memberships_tenant on memberships(tenant_id);
