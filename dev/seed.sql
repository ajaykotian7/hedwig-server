-- Dev data: 4 users, 3 chats, 30,000 messages. Safe to rerun: it wipes everything first.
-- Run: docker compose exec -T postgres psql -U hedwig -d hedwig -v ON_ERROR_STOP=1 < dev/seed.sql
begin;

truncate users, chats, chat_participants, messages;

insert into users (phone_number, name, about) values
    ('+919999999999', 'Ajay',  default),
    ('+919999999998', 'Riya',  'Busy'),
    ('+919999999997', 'Kabir', default),
    ('+919999999996', null,    default);   -- signed up but hasn't set up a profile

-- One chat per pair. direct_key = the two ids, smaller first, like Chat.idFor.
insert into chats (direct_key)
select least(u1.id, u2.id)::text || '_' || greatest(u1.id, u2.id)::text
from (values ('Ajay', 'Riya'), ('Ajay', 'Kabir'), ('Riya', 'Kabir')) as pair (name1, name2)
join users u1 on u1.name = pair.name1
join users u2 on u2.name = pair.name2;

-- Both members of every chat, read back out of direct_key.
insert into chat_participants (chat_id, user_id)
select id, split_part(direct_key, '_', 1)::uuid from chats
union all
select id, split_part(direct_key, '_', 2)::uuid from chats;

-- 10,000 messages per chat, one a minute, the two members taking turns, the newest just now.
insert into messages (id, chat_id, sender_id, text, created_at)
select gen_random_uuid(),
       c.id,
       split_part(c.direct_key, '_', 1 + i % 2)::uuid,
       'Message ' || i,
       now() - (10000 - i) * interval '1 minute'
from chats c
cross join generate_series(1, 10000) as i;

-- Copy each chat's newest message into its summary columns.
update chats c
set last_message_text = m.text,
    last_message_at   = m.created_at,
    last_sender_id    = m.sender_id
from (
    select distinct on (chat_id) chat_id, text, created_at, sender_id
    from messages
    order by chat_id, created_at desc
) m
where m.chat_id = c.id;

commit;

analyze;   -- refresh the statistics the query planner uses to choose a plan