-- Run this once in MySQL Workbench or the mysql terminal:
--   mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS tradesim;
USE tradesim;

CREATE TABLE IF NOT EXISTS traders (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)   NOT NULL,
    cash_balance  DECIMAL(15, 2) NOT NULL DEFAULT 0 CHECK (cash_balance >= 0)
);

CREATE TABLE IF NOT EXISTS holdings (
    trader_id  INT         NOT NULL,
    symbol     VARCHAR(10) NOT NULL,
    quantity   INT         NOT NULL CHECK (quantity >= 0),
    PRIMARY KEY (trader_id, symbol),
    FOREIGN KEY (trader_id) REFERENCES traders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    trader_id      INT            NOT NULL,
    symbol         VARCHAR(10)    NOT NULL,
    side           ENUM('BUY', 'SELL')                               NOT NULL,
    type           ENUM('LIMIT', 'MARKET')                           NOT NULL,
    price          DECIMAL(15, 2),
    quantity       INT            NOT NULL,
    remaining_qty  INT            NOT NULL,
    status         ENUM('OPEN', 'PARTIAL', 'FILLED', 'CANCELLED')   NOT NULL DEFAULT 'OPEN',
    created_at     TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (trader_id) REFERENCES traders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS trades (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    buy_order_id   INT            NOT NULL,
    sell_order_id  INT            NOT NULL,
    symbol         VARCHAR(10)    NOT NULL,
    price          DECIMAL(15, 2) NOT NULL,
    quantity       INT            NOT NULL,
    executed_at    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (buy_order_id)  REFERENCES orders(id),
    FOREIGN KEY (sell_order_id) REFERENCES orders(id)
);
