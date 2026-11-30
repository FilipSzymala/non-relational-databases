CREATE TABLE IF NOT EXISTS bank.clients_by_id (
    client_id uuid PRIMARY KEY,
    personal_id text,
    first_name text,
    last_name text,
    country text,
    city text,
    street text,
    street_number text,
    apartment_number text,
    zip_code text
);

CREATE TABLE IF NOT EXISTS bank.clients_by_personal_id (
    personal_id text PRIMARY KEY,
    client_id uuid,
    first_name text,
    last_name text,
    country text,
    city text,
    street text,
    street_number text,
    apartment_number text,
    zip_code text
);

CREATE TABLE IF NOT EXISTS bank.accounts_by_id (
    account_id uuid PRIMARY KEY,
    version uuid,
    owner_id uuid,
    created_at timestamp,
    account_number text,
    balance decimal,
    status text,
    account_type text,
    tier text,
    annual_interest_rate decimal,
    last_interest_month text
);

CREATE TABLE IF NOT EXISTS bank.accounts_by_number (
    account_number text PRIMARY KEY,
    account_id uuid,
    owner_id uuid,
    created_at timestamp,
    balance decimal,
    status text,
    account_type text,
    tier text,
    annual_interest_rate decimal,
    last_interest_month text
);

CREATE TABLE IF NOT EXISTS bank.accounts_by_owner (
    owner_id uuid,
    account_id uuid,
    created_at timestamp,
    account_number text,
    balance decimal,
    status text,
    account_type text,
    tier text,
    annual_interest_rate decimal,
    last_interest_month text,
    PRIMARY KEY ((owner_id), account_id)
);

CREATE TABLE IF NOT EXISTS bank.operations_by_id (
    operation_id uuid PRIMARY KEY,
    occurred_at timestamp,
    amount decimal,
    operation_type text,
    source_account_id uuid,
    target_account_id uuid,
    operation_account_id uuid,
    atm_id text,
    interest_month text
);

CREATE TABLE IF NOT EXISTS bank.operations_by_account (
    account_id uuid,
    occurred_at timestamp,
    operation_id uuid,
    amount decimal,
    operation_type text,
    source_account_id uuid,
    target_account_id uuid,
    operation_account_id uuid,
    atm_id text,
    interest_month text,
    PRIMARY KEY ((account_id), occurred_at, operation_id)
) WITH CLUSTERING ORDER BY (occurred_at DESC, operation_id ASC);
