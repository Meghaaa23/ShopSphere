-- ShopSphere reference schema (MySQL 8) -- for documentation / the DB report.
-- The running app creates these tables automatically via Hibernate (spring.jpa.hibernate.ddl-auto=update),
-- so you do NOT need to run this by hand. It mirrors the JPA entities exactly.

CREATE DATABASE IF NOT EXISTS shopsphere;
USE shopsphere;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,                 -- CUSTOMER | ADMIN
    created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE categories (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255)  NOT NULL,
    description VARCHAR(1000),
    price       DECIMAL(10,2) NOT NULL,
    stock_qty   INT           NOT NULL,
    image_url   VARCHAR(255),
    category_id BIGINT,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE TABLE addresses (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    line1       VARCHAR(255) NOT NULL,
    city        VARCHAR(255) NOT NULL,
    postal_code VARCHAR(255) NOT NULL,
    phone       VARCHAR(255),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL,
    CONSTRAINT uq_cart_user_product UNIQUE (user_id, product_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE TABLE orders (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT        NOT NULL,
    order_date          DATETIME(6)   NOT NULL,
    status              VARCHAR(20)   NOT NULL,          -- NEW | PAID | SHIPPED | CANCELLED
    total_amount        DECIMAL(10,2) NOT NULL,
    shipping_address_id BIGINT,
    CONSTRAINT fk_orders_user    FOREIGN KEY (user_id)             REFERENCES users (id),
    CONSTRAINT fk_orders_address FOREIGN KEY (shipping_address_id) REFERENCES addresses (id)
);

CREATE TABLE order_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT        NOT NULL,
    product_id BIGINT        NOT NULL,
    quantity   INT           NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,                   -- price snapshot at purchase time
    CONSTRAINT fk_items_order   FOREIGN KEY (order_id)   REFERENCES orders (id),
    CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE TABLE payments (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT        NOT NULL UNIQUE,
    amount   DECIMAL(10,2) NOT NULL,
    method   VARCHAR(30)   NOT NULL,                     -- CREDIT_CARD | DEBIT_CARD | UPI | CASH_ON_DELIVERY
    status   VARCHAR(20)   NOT NULL,                     -- PENDING | SUCCESS | FAILED | REFUNDED
    paid_at  DATETIME(6),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders (id)
);

CREATE TABLE reviews (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    product_id BIGINT       NOT NULL,
    rating     INT          NOT NULL,
    comment    VARCHAR(1000),
    created_at DATETIME(6)  NOT NULL,
    CONSTRAINT uq_review_user_product UNIQUE (user_id, product_id),
    CONSTRAINT fk_reviews_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products (id)
);
