

create table if not exists articles (
    id bigint generated always as identity primary key,
    owner_id bigint not null,
    authors varchar(150) not null,
    title text not null,
    topic text not null,
    keywords varchar(200) not null,
    publication_year int not null check (publication_year > 0)
);

alter table articles add column if not exists pdf_name varchar(255);
alter table articles add column if not exists pdf_storage_key varchar(255);

create table if not exists users (
    id bigint generated always as identity primary key,
    login varchar(150) not null unique,
    password varchar(300) not null

);
