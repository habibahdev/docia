create table conversation (
    id uuid primary key,
    created_at timestamptz not null
);

create table message (
    id bigserial primary key,
    conversation_id uuid not null references conversation (id) on delete cascade,
    role varchar(20) not null,
    content text not null,
    sources jsonb,
    created_at timestamptz not null
);

create index idx_message_conversation on message (conversation_id, created_at);