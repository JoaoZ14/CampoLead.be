CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE tenants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(500) NOT NULL,
    tenant_type VARCHAR(50),
    invite_code VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_tenants_invite_code ON tenants (invite_code) WHERE invite_code IS NOT NULL;

CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE RESTRICT,
    email VARCHAR(320) NOT NULL,
    name VARCHAR(500) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'SELLER',
    phone VARCHAR(32),
    region_state_uf VARCHAR(4),
    region_city VARCHAR(200),
    region_macro VARCHAR(200),
    document_cpf VARCHAR(20),
    onboarding_completed BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_app_users_email UNIQUE (email)
);

CREATE INDEX idx_app_users_tenant ON app_users (tenant_id);

CREATE TABLE producers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE CASCADE,
    name VARCHAR(500) NOT NULL,
    phone VARCHAR(64),
    email VARCHAR(320),
    city VARCHAR(200),
    state_uf VARCHAR(4),
    farm_name VARCHAR(500),
    document VARCHAR(64),
    client_type VARCHAR(100),
    preferred_time VARCHAR(200),
    preferred_channels JSONB,
    region VARCHAR(200),
    cep VARCHAR(20),
    address_note TEXT,
    travel_time VARCHAR(200),
    logistics_note TEXT,
    main_crops JSONB,
    area_ha DOUBLE PRECISION,
    potential_size VARCHAR(200),
    buying_window VARCHAR(200),
    technical_notes TEXT,
    priority_level VARCHAR(20),
    commercial_status VARCHAR(50),
    potential_range VARCHAR(200),
    payment_profile VARCHAR(200),
    competitors VARCHAR(500),
    interested_products JSONB,
    notes JSONB,
    tags JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_producers_tenant ON producers (tenant_id);
CREATE INDEX idx_producers_name ON producers (tenant_id, lower(name));

CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE CASCADE,
    name VARCHAR(500) NOT NULL,
    category VARCHAR(50) NOT NULL,
    brand VARCHAR(200),
    unit VARCHAR(20) NOT NULL,
    default_price NUMERIC(18, 4) NOT NULL DEFAULT 0,
    sku VARCHAR(120),
    ncm VARCHAR(20),
    cest VARCHAR(20),
    gtin VARCHAR(32),
    default_cfop VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_products_tenant ON products (tenant_id);

CREATE TABLE visits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE CASCADE,
    producer_id UUID NOT NULL REFERENCES producers (id) ON DELETE CASCADE,
    producer_name VARCHAR(500),
    occurred_at TIMESTAMPTZ NOT NULL,
    type VARCHAR(30) NOT NULL,
    outcome VARCHAR(30) NOT NULL,
    notes TEXT,
    photo_url VARCHAR(2000),
    next_action_type VARCHAR(30) NOT NULL,
    next_action_due_at DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_visits_tenant ON visits (tenant_id);
CREATE INDEX idx_visits_producer ON visits (producer_id);

CREATE TABLE sales (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE CASCADE,
    producer_id UUID NOT NULL REFERENCES producers (id) ON DELETE RESTRICT,
    producer_name VARCHAR(500),
    occurred_at TIMESTAMPTZ NOT NULL,
    total_value NUMERIC(18, 4) NOT NULL DEFAULT 0,
    discount_value NUMERIC(18, 4) NOT NULL DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_sales_tenant ON sales (tenant_id);
CREATE INDEX idx_sales_producer ON sales (producer_id);

CREATE TABLE sale_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_id UUID NOT NULL REFERENCES sales (id) ON DELETE CASCADE,
    product_id UUID REFERENCES products (id) ON DELETE SET NULL,
    name_snapshot VARCHAR(500) NOT NULL,
    unit_snapshot VARCHAR(20) NOT NULL,
    qty NUMERIC(18, 4) NOT NULL,
    unit_price NUMERIC(18, 4) NOT NULL,
    subtotal NUMERIC(18, 4) NOT NULL
);

CREATE INDEX idx_sale_items_sale ON sale_items (sale_id);

CREATE TABLE sync_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants (id) ON DELETE CASCADE,
    idempotency_key VARCHAR(200),
    event_type VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_sync_idempotency ON sync_events (tenant_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;
