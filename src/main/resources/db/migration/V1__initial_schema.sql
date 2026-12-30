create table person (
    id integer auto_increment primary key,
    name varchar(255),
    cpf varchar(255) unique,
    email varchar(255) unique,
    password varchar(255),
    created_at date,
    active boolean,
    updated_at timestamp,
    version bigint
);

create table profiles (
    person_id integer not null,
    profiles integer,
    foreign key (person_id) references person (id)
);

create table customer (
    id integer primary key,
    department varchar(255),
    phone varchar(255),
    workplace varchar(255),
    foreign key (id) references person (id)
);

create table technician (
    id integer primary key,
    specialty varchar(255),
    phone varchar(255),
    foreign key (id) references person (id)
);

create table ticket (
    id integer auto_increment primary key,
    created_at date,
    closed_at date,
    priority_id integer,
    category_id integer,
    status_id integer,
    updated_at timestamp,
    due_at date,
    version bigint,
    title varchar(255),
    observation varchar(255),
    customer_id integer,
    technician_id integer,
    foreign key (customer_id) references customer (id),
    foreign key (technician_id) references technician (id)
);

create table ticket_comment (
    id integer auto_increment primary key,
    text varchar(255),
    created_at timestamp,
    ticket_id integer,
    author_id integer,
    foreign key (ticket_id) references ticket (id),
    foreign key (author_id) references person (id)
);

create table customer_invite (
    id integer auto_increment primary key,
    email varchar(255) not null,
    token_hash varchar(64) not null unique,
    expires_at timestamp not null,
    used_at timestamp
);

create table password_reset_token (
    id integer auto_increment primary key,
    token_hash varchar(64) not null unique,
    person_id integer not null,
    expires_at timestamp not null,
    used_at timestamp,
    foreign key (person_id) references person (id)
);

create table email_change_token (
    id integer auto_increment primary key,
    token_hash varchar(64) not null unique,
    person_id integer not null,
    new_email varchar(255) not null,
    expires_at timestamp not null,
    used_at timestamp,
    foreign key (person_id) references person (id)
);