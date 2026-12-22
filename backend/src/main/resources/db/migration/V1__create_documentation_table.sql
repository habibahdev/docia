create extension if not exists vector;

create table documentation_version (
    id bigserial primary key,
    technology varchar(100) not null,
    version varchar(30) not null,
    status varchar(20) not null,
    unique (technology, version)
);

create table chunk (
    id bigserial primary key,
    version_id bigint not null references documentation_version (id) on delete cascade,
    section varchar(500) not null,
    source_file varchar(500) not null,
    content text not null,
    embedding vector(768),
    search_text tsvector generated always as (to_tsvector('english', section || ' ' || content)) stored
);

create index idx_chunk_version on chunk (version_id);
create index idx_chunk_search on chunk using gin (search_text);
create index idx_chunk_embedding on chunk using hnsw (embedding vector_cosine_ops);