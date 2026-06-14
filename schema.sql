DROP SCHEMA public CASCADE;
CREATE SCHEMA public;

CREATE TYPE discount_type_enum AS ENUM ('none', 'percentage', 'fixed');
CREATE TYPE quote_status_enum AS ENUM ('draft', 'sent', 'approved', 'rejected', 'expired');
CREATE TYPE order_status_enum AS ENUM ('pending', 'confirmed', 'in_progress', 'completed', 'cancelled');
CREATE TYPE payment_status_enum AS ENUM ('pending', 'paid', 'failed', 'refunded');
CREATE TYPE payment_method_enum AS ENUM ('cash', 'bank_transfer', 'debit_card', 'credit_card', 'other');
CREATE TYPE complexity_level_enum AS ENUM ('low', 'medium', 'high');
CREATE TYPE role_enum AS ENUM ('admin', 'comercial');

-- =========================================================
-- Tabla: user
-- =========================================================
CREATE TABLE app_user (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    email VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role role_enum NOT NULL DEFAULT 'comercial',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_email UNIQUE (email)
);

CREATE INDEX idx_app_user_username ON app_user(username);
CREATE INDEX idx_app_user_role ON app_user(role);
-- =========================================================
-- Tabla: catalog
-- Catalogo de servicios
-- =========================================================
CREATE TABLE catalog (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    price NUMERIC(12,0) NOT NULL DEFAULT 0,
    estimated_base_hours NUMERIC(10,2) NOT NULL DEFAULT 0,
	image_url VARCHAR(255),

    CONSTRAINT uq_catalog_name UNIQUE (name),
    CONSTRAINT chk_catalog_price CHECK (price >= 0),
    CONSTRAINT chk_catalog_hours CHECK (estimated_base_hours >= 0)
);

-- =========================================================
-- Tabla: items
-- Ítems/base del catálogo
-- =========================================================
CREATE TABLE item (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    base_unit_price NUMERIC(12,0) NOT NULL,
    base_estimated_hours NUMERIC(10,2) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT uq_items_name UNIQUE (name),
    CONSTRAINT chk_items_price_positive CHECK (base_unit_price > 0),
    CONSTRAINT chk_items_hours_positive CHECK (base_estimated_hours >= 0)
);

-- =========================================================
-- Tabla: catalog_items
-- =========================================================
CREATE TABLE catalog_item (
    id SERIAL PRIMARY KEY,
    catalog_id INT NOT NULL,
    item_id INT NOT NULL,
	is_optional BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    complexity_level complexity_level_enum NOT NULL DEFAULT 'medium',
    price_override NUMERIC(12,0) DEFAULT NULL,
    hours_override NUMERIC(10,2) DEFAULT NULL,

    CONSTRAINT fk_catalog_item_catalog
        FOREIGN KEY (catalog_id) REFERENCES catalog(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_catalog_item_item
        FOREIGN KEY (item_id) REFERENCES item(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT uq_catalog_item UNIQUE (catalog_id, item_id),
    CONSTRAINT chk_catalog_item_price_override CHECK (price_override IS NULL OR price_override > 0),
    CONSTRAINT chk_catalog_item_hours_override CHECK (hours_override IS NULL OR hours_override >= 0)
);

-- =========================================================
-- Tabla: customer
-- =========================================================
CREATE TABLE customer (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    company_name VARCHAR(150),
    phone VARCHAR(30),
    address TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_customer_user
        FOREIGN KEY (user_id) REFERENCES app_user(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT uq_customer_user UNIQUE (user_id)
);

-- =========================================================
-- Tabla: quote
-- =========================================================
CREATE TABLE quote (
    id SERIAL PRIMARY KEY,
    customer_id INT,
    user_id INT,
    guest_name VARCHAR(150),
    guest_email VARCHAR(150),
    guest_phone VARCHAR(30),
    status quote_status_enum NOT NULL DEFAULT 'draft',
    discount_type discount_type_enum NOT NULL DEFAULT 'none',
    discount_value NUMERIC(12,0) NOT NULL DEFAULT 0,
	discount_amount NUMERIC(12,0) NOT NULL DEFAULT 0,
    subtotal NUMERIC(12,0) NOT NULL DEFAULT 0,
    total NUMERIC(12,0) NOT NULL DEFAULT 0,
	estimated_hours NUMERIC(10,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valid_until DATE NOT NULL,

    CONSTRAINT fk_quotes_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_quotes_user
        FOREIGN KEY (user_id) REFERENCES app_user(id)
        ON UPDATE CASCADE ON DELETE SET NULL,

    CONSTRAINT chk_quotes_discount_value CHECK (discount_value >= 0),
    CONSTRAINT chk_quotes_subtotal_nonnegative CHECK (subtotal >= 0),
    CONSTRAINT chk_quotes_discount_amount_nonnegative CHECK (discount_amount >= 0),
    CONSTRAINT chk_quotes_total_nonnegative CHECK (total >= 0),

    CONSTRAINT chk_quotes_customer_or_guest CHECK (
        customer_id IS NOT NULL
        OR guest_name IS NOT NULL
        OR guest_email IS NOT NULL
        OR guest_phone IS NOT NULL
    )
);

-- =========================================================
-- Tabla: quote_item
-- =========================================================
CREATE TABLE quote_item (
    id SERIAL PRIMARY KEY,
    quote_id INT NOT NULL,
    catalog_item_id INT NOT NULL,
    quantity NUMERIC(12,2) NOT NULL,
    unit_price NUMERIC(12,0) NOT NULL,
    estimated_hours NUMERIC(10,2) NOT NULL,
    line_total NUMERIC(12,0) NOT NULL,

    CONSTRAINT fk_quote_item_quote
        FOREIGN KEY (quote_id) REFERENCES quote(id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT fk_quote_item_catalog_item
        FOREIGN KEY (catalog_item_id) REFERENCES catalog_item(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT uq_quote_item_quote_catalog_item UNIQUE (quote_id, catalog_item_id),
    CONSTRAINT chk_quote_item_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_quote_item_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT chk_quote_item_estimated_hours_nonnegative CHECK (estimated_hours >= 0),
    CONSTRAINT chk_quote_item_line_total_nonnegative CHECK (line_total >= 0)
);

-- =========================================================
-- Tabla: order
-- =========================================================
CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    quote_id INT NOT NULL,
    user_id INT,
    status order_status_enum NOT NULL DEFAULT 'pending',
    subtotal NUMERIC(12,0) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(12,0) NOT NULL DEFAULT 0,
    total NUMERIC(12,0) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    start_date DATE,
    estimated_delivery_date DATE,

    CONSTRAINT fk_order_customer
        FOREIGN KEY (customer_id) REFERENCES customer(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_order_quote
        FOREIGN KEY (quote_id) REFERENCES quote(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_order_user
        FOREIGN KEY (user_id) REFERENCES app_user(id)
        ON UPDATE CASCADE ON DELETE SET NULL,

	CONSTRAINT uq_order_quote UNIQUE (quote_id),
    CONSTRAINT chk_order_subtotal_nonnegative CHECK (subtotal >= 0),
    CONSTRAINT chk_order_discount_amount_nonnegative CHECK (discount_amount >= 0),
    CONSTRAINT chk_order_total_nonnegative CHECK (total >= 0),
    CONSTRAINT chk_order_delivery_date CHECK (
        estimated_delivery_date IS NULL
        OR start_date IS NULL
        OR estimated_delivery_date >= start_date
    )
);

-- =========================================================
-- Tabla: order_item
-- =========================================================
CREATE TABLE order_item (
    id SERIAL PRIMARY KEY,
    order_id INT NOT NULL,
    catalog_item_id INT NOT NULL,
    quantity NUMERIC(12,2) NOT NULL,
    unit_price NUMERIC(12,0) NOT NULL,
    line_total NUMERIC(12,0) NOT NULL,
	estimated_hours NUMERIC(10,2) NOT NULL,

    CONSTRAINT fk_order_item_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT fk_order_items_catalog_item
        FOREIGN KEY (catalog_item_id) REFERENCES catalog_item(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT uq_order_item_order_catalog_item UNIQUE (order_id, catalog_item_id),
    CONSTRAINT chk_order_item_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_order_item_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT chk_order_item_estimated_hours_nonnegative CHECK (estimated_hours >= 0),
    CONSTRAINT chk_order_item_line_total_nonnegative CHECK (line_total >= 0)
);

CREATE TYPE payment_milestone_enum AS ENUM ('initial', 'progress_50', 'progress_100');

-- =========================================================
-- Tabla: payment
-- =========================================================
CREATE TABLE payment (
    id SERIAL PRIMARY KEY,
    order_id INT NOT NULL,
    quote_id INT,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    amount NUMERIC(12,0) NOT NULL,
    payment_method payment_method_enum NOT NULL,
    status payment_status_enum NOT NULL DEFAULT 'pending',
    milestone payment_milestone_enum NOT NULL DEFAULT 'initial',
    percentage NUMERIC(5,2) NOT NULL DEFAULT 0,
    transaction_reference VARCHAR(120),

    CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT fk_payments_quote
        FOREIGN KEY (quote_id) REFERENCES quote(id)
        ON UPDATE CASCADE ON DELETE SET NULL,

    CONSTRAINT uq_payments_transaction_reference UNIQUE (transaction_reference),
    CONSTRAINT chk_payments_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_payments_percentage CHECK (percentage >= 0 AND percentage <= 100)
);

-- =========================================================
-- availability_slot ELIMINADA - disponibilidad calculada dinámicamente
-- Lun-Sáb 8:00-16:00 = 8h/día, capacity via generate_series
-- =========================================================

-- =========================================================
-- Tabla: order_item_slot
-- Relación N:M entre order_items y fechas de trabajo
-- =========================================================
CREATE TABLE order_item_slot (
    id SERIAL PRIMARY KEY,
    order_item_id INT NOT NULL,
    slot_date DATE NOT NULL,
    assigned_hours NUMERIC(10,2) NOT NULL,
    completed_hours NUMERIC(10,2) NOT NULL DEFAULT 0,
    completed_at TIMESTAMP NULL,
    completed_by INT NULL,

    CONSTRAINT fk_order_item_slots_order_item
        FOREIGN KEY (order_item_id) REFERENCES order_item(id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT fk_ois_completed_by
        FOREIGN KEY (completed_by) REFERENCES app_user(id)
        ON DELETE SET NULL,

    CONSTRAINT uq_ois_item_date UNIQUE (order_item_id, slot_date),
    CONSTRAINT chk_order_item_slot_assigned_positive CHECK (assigned_hours > 0),
    CONSTRAINT chk_order_item_slot_completed_nonnegative CHECK (completed_hours >= 0),
    CONSTRAINT chk_order_item_slot_completed_max CHECK (completed_hours <= assigned_hours)
);


-- =========================================================
-- Índices útiles
-- =========================================================
CREATE INDEX idx_customer_company_name ON customer(company_name);

CREATE INDEX idx_catalog_name ON catalog(name);
CREATE INDEX idx_item_name ON item(name);

CREATE INDEX idx_catalog_item_catalog_id ON catalog_item(catalog_id);
CREATE INDEX idx_catalog_item_item_id ON catalog_item(item_id);
CREATE INDEX idx_catalog_item_complexity ON catalog_item(complexity_level);

CREATE INDEX idx_quote_customer_id ON quote(customer_id);
CREATE INDEX idx_quote_user_id ON quote(user_id);
CREATE INDEX idx_quote_status ON quote(status);
CREATE INDEX idx_quote_created_at ON quote(created_at);
CREATE INDEX idx_quote_valid_until ON quote(valid_until);

CREATE INDEX idx_quote_item_quote_id ON quote_item(quote_id);
CREATE INDEX idx_quote_item_catalog_item_id ON quote_item(catalog_item_id);

CREATE INDEX idx_order_customer_id ON orders(customer_id);
CREATE INDEX idx_order_quote_id ON orders(quote_id);
CREATE INDEX idx_order_user_id ON orders(user_id);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_order_created_at ON orders(created_at);
CREATE INDEX idx_order_start_date ON orders(start_date);

CREATE INDEX idx_order_item_order_id ON order_item(order_id);
CREATE INDEX idx_order_item_catalog_item_id ON order_item(catalog_item_id);

CREATE INDEX idx_payment_order_id ON payment(order_id);
CREATE INDEX idx_payment_quote_id ON payment(quote_id);
CREATE INDEX idx_payment_status ON payment(status);
CREATE INDEX idx_payment_milestone ON payment(milestone);
CREATE INDEX idx_payment_payment_date ON payment(payment_date);

CREATE INDEX idx_order_item_slot_order_item_id ON order_item_slot(order_item_id);
CREATE INDEX idx_order_item_slot_slot_date ON order_item_slot(slot_date);