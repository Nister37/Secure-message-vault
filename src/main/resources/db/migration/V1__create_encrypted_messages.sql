create table app_users (
    id uuid primary key,
    username varchar(64) not null,
    password_hash varchar(100) not null,
    created_at timestamp with time zone not null default current_timestamp,
    constraint uk_app_users_username unique (username)
);

create table encrypted_messages (
    id uuid primary key,
    owner_id uuid not null,
    encrypted_message varchar(54000) not null,
    created_at timestamp with time zone not null default current_timestamp,
    constraint fk_encrypted_messages_owner
        foreign key (owner_id) references app_users (id)
);

create index idx_encrypted_messages_owner_created
    on encrypted_messages (owner_id, created_at desc, id desc);

insert into app_users (id, username, password_hash)
values
    (
        '11111111-1111-1111-1111-111111111111',
        'pawel',
        '$2a$10$dGqN6eFh4UM9e4Y5OduceuiOb8XIe.dWZix/IsULsnwniUvKxc5eS'
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        'tomasz',
        '$2a$10$mfPg5b58xTnSfdgPZByQveQcq7jJ6XL/6GYlGivylVmiSPAQAc/Uq'
    );
