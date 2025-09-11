-- VIPKm Giftcards – Flyway V1: Giftcard (B) Ledger + Keys + Audit
create table if not exists wallet_ledger (
  id bigserial primary key,
  user_id bigint not null,
  entry_type varchar(16) not null, -- CREDIT | DEBIT
  amount_cents bigint not null,
  currency varchar(8) not null default 'EUR',
  description varchar(255),
  created_at timestamp without time zone not null default now()
);

create index if not exists idx_wallet_ledger_user on wallet_ledger(user_id);

create table if not exists redemption_key (
  id bigserial primary key,
  user_id bigint not null,
  key_value varchar(64) not null unique,
  status varchar(16) not null, -- PENDING | VALIDATED | USED | EXPIRED
  amount_cap_cents bigint,
  expires_at timestamp without time zone,
  created_at timestamp without time zone not null default now()
);

create index if not exists idx_redemption_key_key on redemption_key(key_value);

create table if not exists audit_log (
  id bigserial primary key,
  user_id bigint,
  action varchar(64) not null,
  details text,
  created_at timestamp without time zone not null default now()
);