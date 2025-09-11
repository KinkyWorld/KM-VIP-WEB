-- WebAuthn credentials table (persist public key & counter)
create table if not exists webauthn_credential (
  id bigserial primary key,
  user_id bigint not null,
  credential_id bytea not null unique,
  public_key_cose bytea not null,
  sign_count bigint not null default 0,
  transports varchar(128),
  created_at timestamp without time zone not null default now()
);
create index if not exists idx_webauthn_user on webauthn_credential(user_id);

-- Optional: enforce status domain in redemption_key
alter table redemption_key
  alter column status type varchar(16);

-- Index for faster lookups
create index if not exists idx_redemption_key_user on redemption_key(user_id);