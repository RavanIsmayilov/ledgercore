alter table reconciliation_runs
    add column accounts_checked int not null default 0,
    add column discrepancy_count int not null default 0;

alter table outbox_events drop constraint outbox_events_event_type_check;
alter table outbox_events add constraint outbox_events_event_type_check check (event_type in (
    'TRANSACTION_POSTED', 'TRANSACTION_REVERSED', 'ACCOUNT_FROZEN', 'ACCOUNT_UNFROZEN', 'ACCOUNT_CLOSED',
    'RECONCILIATION_COMPLETED', 'RECONCILIATION_DISCREPANCY_FOUND'));
