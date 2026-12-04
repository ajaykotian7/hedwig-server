-- One-to-one chats. Replaces chats/{chatId}: the summary the chats list shows.
create table chats (
    id                uuid        primary key default gen_random_uuid(),
    direct_key        text        not null unique,  -- both user ids sorted and joined with '_', like Chat.idFor
    last_message_text text,
    last_message_at   timestamptz,
    last_sender_id    uuid        references users (id),
    created_at        timestamptz not null default now()
);

-- Who is in which chat, with their own unread count. Replaces the participants list and the unread map.
create table chat_participants (
    chat_id      uuid        not null references chats (id) on delete cascade,
    user_id      uuid        not null references users (id) on delete cascade,
    unread_count integer     not null default 0 check (unread_count >= 0),
    last_read_at timestamptz,
    primary key (chat_id, user_id)
);

-- The primary key index starts with chat_id, so it can't find "all chats of a user". This one can.
create index chat_participants_user_id_idx on chat_participants (user_id);

-- Replaces the chats/{chatId}/messages sub-collection.
create table messages (
    id         uuid        primary key,   -- made by the client, so a retried send can't create a duplicate
    chat_id    uuid        not null references chats (id) on delete cascade,
    sender_id  uuid        not null references users (id),
    text       text        not null check (char_length(text) between 1 and 4000),
    created_at timestamptz not null default now()
);

-- "The latest messages of chat X" reads this index in order and stops after one page.
create index messages_chat_id_created_at_idx on messages (chat_id, created_at);