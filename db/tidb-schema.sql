-- Run this on the TiDB database before starting the application.
-- Conversation schema (compatible with MemoryService).
CREATE TABLE IF NOT EXISTS conversations (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS conversation_messages (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT UNSIGNED NOT NULL,
    payload JSON NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conversation_messages_lookup (conversation_id, id),
    CONSTRAINT fk_conversation_messages_conversation
        FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
);

-- Minimal store-data contract for the two existing tools.
-- These tables start empty: import/map real demo-safe store data before testing order/customer lookups.
CREATE TABLE IF NOT EXISTS store_customers (
    id BIGINT UNSIGNED NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NULL,
    city VARCHAR(120) NULL
);

CREATE TABLE IF NOT EXISTS store_orders (
    id BIGINT UNSIGNED NOT NULL PRIMARY KEY,
    customer_id BIGINT UNSIGNED NOT NULL,
    status VARCHAR(80) NOT NULL,
    shipping_carrier VARCHAR(120) NULL,
    total_amount DECIMAL(12,2) NULL,
    currency CHAR(3) NULL,
    INDEX idx_store_orders_customer (customer_id),
    CONSTRAINT fk_store_orders_customer FOREIGN KEY (customer_id)
        REFERENCES store_customers(id)
);
