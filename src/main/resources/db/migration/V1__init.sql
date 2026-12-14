CREATE TABLE authors (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE books (
    id        BIGSERIAL PRIMARY KEY,
    title     VARCHAR(255) NOT NULL,
    author_id BIGINT NOT NULL REFERENCES authors(id)
);

-- customers
create table customers (
    id          bigserial primary key,
    name        varchar(100) not null,
    email       varchar(150) not null,
    constraint uq_customers_email unique (email)
);

-- orders
create table orders (
    id            bigserial primary key,
    customer_name varchar(50) not null,
    version       bigint not null default 0
);

-- order_lines: FK на orders
create table order_lines (
    id           bigserial primary key,
    order_id     bigint not null,
    product_name varchar(100) not null,
    quantity     int not null,
    constraint fk_order_lines_order foreign key (order_id) references orders (id)
);

-- accounts (задание 3)
create table accounts (
    id            bigserial primary key,
    number        varchar(50) not null,
    balance_cents bigint not null,
    constraint uq_accounts_number unique (number)
);

-- tickets (задание 6)
create table tickets (
    id         bigserial primary key,
    title      varchar(200) not null,
    status     varchar(20) not null,
    created_at timestamptz not null,
    assignee   varchar(100)
);

-- users (задание 8)
create table users (
    id    bigserial primary key,
    name  varchar(100) not null,
    email varchar(150) not null,
    constraint uq_users_email unique (email)
);

-- check constraint: количество положительное
alter table order_lines
    add constraint ck_order_lines_quantity_positive check (quantity > 0);