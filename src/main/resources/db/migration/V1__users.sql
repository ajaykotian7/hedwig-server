-- Users. Replaces the users/{uid} documents in Firestore.
create table users (
    id           uuid        primary key default gen_random_uuid(),
    phone_number text        not null unique
                             check (phone_number ~ '^\+[1-9][0-9]{6,14}$'),   -- E.164, e.g. +919999999999
    name         text        check (char_length(name) between 1 and 25),      -- null until profile setup
    about        text        not null default 'Hey there! I am using hedwig.'
                             check (char_length(about) <= 139),
    created_at   timestamptz not null default now(),
    updated_at   timestamptz not null default now()
);