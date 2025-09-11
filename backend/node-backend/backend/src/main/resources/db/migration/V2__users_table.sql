-- Users table normalized for Postgres + WebAuthn fields
create table if not exists users (
  id bigserial primary key,
  role varchar(32) not null,
  name_or_nick varchar(128),
  email varchar(160) unique,
  password_hash varchar(255),
  age integer,
  travel_pin varchar(32),
  secret_word varchar(64),
  license_status varchar(64),
  has_formal_photo boolean,
  has_vehicle_photos boolean,
  auth_token varchar(512),
  web_authn_credential_id bytea,
  web_authn_enabled boolean default false
);

create index if not exists idx_users_role on users(role);