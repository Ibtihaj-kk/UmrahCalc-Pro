-- Supabase SQL Migration: 001_initial_schema.sql
-- UmrahCalc Pro - Initial database schema
-- Created: 2026-04-22

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ==========================================
-- TABLE: agencies (for multi-tenancy)
-- ==========================================
CREATE TABLE IF NOT EXISTS agencies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    phone TEXT,
    address TEXT,
    logo_url TEXT,
    brand_color TEXT DEFAULT '#007bff',
    stripe_customer_id TEXT,
    stripe_subscription_id TEXT,
    subscription_status TEXT DEFAULT 'trial', -- 'trial', 'active', 'expired', 'cancelled'
    subscription_plan TEXT,
    max_quotes INTEGER DEFAULT 100,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

COMMENT ON TABLE agencies IS 'Agency/organization accounts';
COMMENT ON COLUMN agencies.stripe_customer_id IS 'Reference to Stripe customer record';
COMMENT ON COLUMN agencies.stripe_subscription_id IS 'Reference to Stripe subscription record';
COMMENT ON COLUMN agencies.subscription_status IS 'Current subscription state';

-- ==========================================
-- TABLE: users (mobile app auth + role-based access)
-- ==========================================
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    email TEXT NOT NULL,
    name TEXT,
    phone TEXT,
    role TEXT DEFAULT 'agent', -- 'owner', 'admin', 'agent'
    avatar_url TEXT,
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_users_agency_id ON users(agency_id);
CREATE INDEX idx_users_email ON users(email);

COMMENT ON TABLE users IS 'Mobile app users with role-based access';
COMMENT ON COLUMN users.role IS 'Access level: owner, admin, or agent';

-- ==========================================
-- TABLE: quotes
-- ==========================================
CREATE TABLE IF NOT EXISTS quotes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    customer_name TEXT NOT NULL,
    customer_email TEXT,
    customer_phone TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'DRAFT', -- 'DRAFT', 'SENT', 'ACCEPTED', 'BOOKED', 'EXPIRED'
    
    -- Dates
    departure_date DATE NOT NULL,
    arrival_date DATE NOT NULL,
    
    -- Pax count
    total_pax INTEGER NOT NULL DEFAULT 1,
    
    -- Costs
    air_ticket_pkr DECIMAL(15, 2) DEFAULT 0,
    total_pkr DECIMAL(15, 2) DEFAULT 0,
    
    -- Margins
    agent_margin_type TEXT DEFAULT 'PERCENTAGE', -- 'PERCENTAGE', 'FIXED'
    agent_margin_value DECIMAL(10, 2) DEFAULT 0,
    margin_amount_pkr DECIMAL(15, 2) DEFAULT 0,
    markup_amount_pkr DECIMAL(15, 2) DEFAULT 0,
    final_total_pkr DECIMAL(15, 2) DEFAULT 0,
    
    -- Line items (JSONB for flexibility)
    makkah_hotels JSONB,
    madinah_hotels JSONB,
    transport JSONB,
    visa_ziyarat JSONB,
    additional_costs JSONB,
    
    -- Notes and expiry
    notes TEXT,
    expiry_date DATE,
    accepted_at TIMESTAMPTZ,
    
    -- Versioning
    version_number INTEGER DEFAULT 1,
    parent_quote_id UUID REFERENCES quotes(id),
    
    -- Timestamps
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_quotes_agency_id ON quotes(agency_id);
CREATE INDEX idx_quotes_status ON quotes(status);
CREATE INDEX idx_quotes_customer_name ON quotes(customer_name);
CREATE INDEX idx_quotes_created_at ON quotes(created_at);
CREATE INDEX idx_quotes_updated_at ON quotes(updated_at);

COMMENT ON TABLE quotes IS 'Quote proposals for Umrah packages';
COMMENT ON COLUMN quotes.agent_margin_type IS 'Margin calculation: percentage-based or fixed amount';
COMMENT ON COLUMN quotes.version_number IS 'Track quote revisions';
COMMENT ON COLUMN quotes.parent_quote_id IS 'Clone tracking';

-- ==========================================
-- TABLE: templates
-- ==========================================
CREATE TABLE IF NOT EXISTS templates (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    name TEXT NOT NULL,
    description TEXT,
    
    -- Template fields (store variable selections)
    display_name_field TEXT,
    customer_name_field TEXT,
    customer_email_field TEXT,
    customer_phone_field TEXT,
    departure_date_field TEXT,
    arrival_date_field TEXT,
    total_pax_field TEXT,
    
    -- Default values for fields
    air_ticket_default DECIMAL(15, 2),
    total_pkr_default DECIMAL(15, 2),
    margin_type_default TEXT,
    margin_value_default DECIMAL(10, 2),
    
    -- Merged quote data (JSONB)
    quote_data JSONB,
    
    -- Timestamps
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_templates_agency_id ON templates(agency_id);
CREATE INDEX idx_templates_name ON templates(name);

COMMENT ON TABLE templates IS 'Reusable quote templates for faster proposal generation';

-- ==========================================
-- TABLE: calendar_events
-- ==========================================
CREATE TABLE IF NOT EXISTS calendar_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    quote_id UUID REFERENCES quotes(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    location TEXT,
    customer_name TEXT NOT NULL,
    event_type TEXT DEFAULT 'quote' -- 'quote', 'flight', 'meeting'
);

CREATE INDEX idx_calendar_events_agency_id ON calendar_events(agency_id);
CREATE INDEX idx_calendar_events_quote_id ON calendar_events(quote_id);
CREATE INDEX idx_calendar_events_start_date ON calendar_events(start_date);

COMMENT ON TABLE calendar_events IS 'Synchronized events from accepted quotes';

-- ==========================================
-- TABLE: quote_snapshots
-- ==========================================
CREATE TABLE IF NOT EXISTS quote_snapshots (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    quote_id UUID NOT NULL,
    version_number INTEGER NOT NULL,
    snapshot_data JSONB NOT NULL,
    created_by TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (quote_id, version_number)
);

CREATE INDEX idx_snapshots_quote_id ON quote_snapshots(quote_id);
CREATE INDEX idx_snapshots_version ON quote_snapshots(version_number);

COMMENT ON TABLE quote_snapshots IS 'Historical versions of quotes for audit/rollback';

-- ==========================================
-- TABLE: audit_logs
-- ==========================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    quote_id UUID REFERENCES quotes(id) ON DELETE SET NULL,
    action TEXT NOT NULL, -- 'CREATE', 'EDIT', 'ACCEPT', 'EXPIRE', 'DELETE', 'CLONE', 'RESTORE'
    agent_name TEXT,
    timestamp TIMESTAMPTZ DEFAULT NOW(),
    details TEXT
);

CREATE INDEX idx_audit_logs_agency_id ON audit_logs(agency_id);
CREATE INDEX idx_audit_logs_quote_id ON audit_logs(quote_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);

COMMENT ON TABLE audit_logs IS 'Audit trail for quote operations';

-- ==========================================
-- TABLE: hotels
-- ==========================================
CREATE TABLE IF NOT EXISTS hotels (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    name TEXT NOT NULL,
    location TEXT NOT NULL, -- 'Makkah', 'Madinah', or specific city
    stars INTEGER DEFAULT 4,
    address TEXT,
    phone TEXT,
    email TEXT,
    website TEXT,
    price_per_night DECIMAL(10, 2) NOT NULL,
    currency TEXT DEFAULT 'PKR',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_hotels_agency_id ON hotels(agency_id);
CREATE INDEX idx_hotels_location ON hotels(location);

COMMENT ON TABLE hotels IS 'Hotel inventory for Makkah and Madinah';

-- ==========================================
-- TABLE: transport
-- ==========================================
CREATE TABLE IF NOT EXISTS transport (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    name TEXT NOT NULL,
    type TEXT NOT NULL, -- 'Private', 'Shared'
    capacity INTEGER NOT NULL,
    price_pkr DECIMAL(10, 2) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_transport_agency_id ON transport(agency_id);
CREATE INDEX idx_transport_type ON transport(type);

COMMENT ON TABLE transport IS 'Transport options (buses, cars, etc.)';

-- ==========================================
-- TABLE: visa_ziyarat
-- ==========================================
CREATE TABLE IF NOT EXISTS visa_ziyarat (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v1mc(),
    agency_id UUID REFERENCES agencies(id) ON DELETE CASCADE NOT NULL,
    name TEXT NOT NULL,
    type TEXT NOT NULL, -- 'Visa', 'Ziyarat'
    price_pkr DECIMAL(10, 2) NOT NULL,
    currency TEXT DEFAULT 'PKR',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_visa_ziyarat_agency_id ON visa_ziyarat(agency_id);

COMMENT ON TABLE visa_ziyarat IS 'Visa and Ziyarat service rates';

-- ==========================================
-- RLS (Row Level Security) POLICIES
-- ==========================================

-- Enable RLS on all tables
ALTER TABLE agencies ENABLE ROW LEVEL SECURITY;
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE quotes ENABLE ROW LEVEL SECURITY;
ALTER TABLE templates ENABLE ROW LEVEL SECURITY;
ALTER TABLE calendar_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE quote_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE hotels ENABLE ROW LEVEL SECURITY;
ALTER TABLE transport ENABLE ROW LEVEL SECURITY;
ALTER TABLE visa_ziyarat ENABLE ROW LEVEL SECURITY;

-- Policies for agencies (public read for self, write for owner)
CREATE POLICY agency_select ON agencies FOR SELECT USING (true);
CREATE POLICY agency_update ON agencies FOR UPDATE USING (auth.uid() = id);

-- Policies for users (own record, agency members)
CREATE POLICY users_select ON users FOR SELECT USING (auth.uid() = id OR agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY users_insert ON users FOR INSERT WITH CHECK (auth.uid() = id);
CREATE POLICY users_update ON users FOR UPDATE USING (auth.uid() = id);

-- Policies for quotes (agency members only)
CREATE POLICY quotes_select ON quotes FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY quotes_insert ON quotes FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY quotes_update ON quotes FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY quotes_delete ON quotes FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for templates (agency members only)
CREATE POLICY templates_select ON templates FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY templates_insert ON templates FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY templates_update ON templates FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY templates_delete ON templates FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for calendar_events (agency members only)
CREATE POLICY calendar_events_select ON calendar_events FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY calendar_events_insert ON calendar_events FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY calendar_events_update ON calendar_events FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY calendar_events_delete ON calendar_events FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for quote_snapshots (read-only for agency members)
CREATE POLICY quote_snapshots_select ON quote_snapshots FOR SELECT USING (quote_id IN (SELECT id FROM quotes WHERE agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid())));

-- Policies for audit_logs (read-only for agency members)
CREATE POLICY audit_logs_select ON audit_logs FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for hotels (agency members only)
CREATE POLICY hotels_select ON hotels FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY hotels_insert ON hotels FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY hotels_update ON hotels FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY hotels_delete ON hotels FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for transport (agency members only)
CREATE POLICY transport_select ON transport FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY transport_insert ON transport FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY transport_update ON transport FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY transport_delete ON transport FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- Policies for visa_ziyarat (agency members only)
CREATE POLICY visa_ziyarat_select ON visa_ziyarat FOR SELECT USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY visa_ziyarat_insert ON visa_ziyarat FOR INSERT WITH CHECK (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY visa_ziyarat_update ON visa_ziyarat FOR UPDATE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));
CREATE POLICY visa_ziyarat_delete ON visa_ziyarat FOR DELETE USING (agency_id IN (SELECT agency_id FROM users WHERE id = auth.uid()));

-- ==========================================
-- TRIGGERS
-- ==========================================

-- Update updated_at timestamp on row update
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_agencies_updated_at BEFORE UPDATE ON agencies FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_quotes_updated_at BEFORE UPDATE ON quotes FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_templates_updated_at BEFORE UPDATE ON templates FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_hotels_updated_at BEFORE UPDATE ON hotels FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_transport_updated_at BEFORE UPDATE ON transport FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_visa_ziyarat_updated_at BEFORE UPDATE ON visa_ziyarat FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ==========================================
-- FUNCTIONS (RPCs)
-- ==========================================

-- Get agency stats (dashboard)
CREATE OR REPLACE FUNCTION get_agency_stats(p_agency_id UUID)
RETURNS JSONB AS $$
DECLARE
    stats JSONB;
BEGIN
    SELECT jsonb_build_object(
        'total_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id),
        'draft_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND status = 'DRAFT'),
        'sent_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND status = 'SENT'),
        'accepted_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND status = 'ACCEPTED'),
        'booked_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND status = 'BOOKED'),
        'expired_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND status = 'EXPIRED'),
        'total_revenue', COALESCE((SELECT SUM(final_total_pkr) FROM quotes WHERE agency_id = p_agency_id AND status IN ('ACCEPTED', 'BOOKED')), 0),
        'this_month_quotes', (SELECT COUNT(*) FROM quotes WHERE agency_id = p_agency_id AND created_at >= date_trunc('month', now())),
        'this_month_revenue', COALESCE((SELECT SUM(final_total_pkr) FROM quotes WHERE agency_id = p_agency_id AND status IN ('ACCEPTED', 'BOOKED') AND created_at >= date_trunc('month', now())), 0)
    ) INTO stats;
    
    RETURN stats;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Sync quote versioned (for cloud sync)
CREATE OR REPLACE FUNCTION sync_quote_versioned(
    p_quote_id UUID,
    p_agency_id UUID,
    p_customer_name TEXT,
    p_customer_email TEXT,
    p_customer_phone TEXT,
    p_status TEXT,
    p_departure_date DATE,
    p_arrival_date DATE,
    p_total_pax INTEGER,
    p_air_ticket_pkr DECIMAL,
    p_total_pkr DECIMAL,
    p_agent_margin_type TEXT,
    p_agent_margin_value DECIMAL,
    p_margin_amount_pkr DECIMAL,
    p_markup_amount_pkr DECIMAL,
    p_final_total_pkr DECIMAL,
    p_makkah_hotels JSONB,
    p_madinah_hotels JSONB,
    p_transport JSONB,
    p_visa_ziyarat JSONB,
    p_additional_costs JSONB,
    p_notes TEXT,
    p_expiry_date DATE,
    p_accepted_at TIMESTAMPTZ,
    p_version_number INTEGER,
    p_parent_quote_id UUID
)
RETURNS UUID AS $$
DECLARE
    v_quote_id UUID;
BEGIN
    -- Insert or update quote
    INSERT INTO quotes (
        id, agency_id, customer_name, customer_email, customer_phone, status,
        departure_date, arrival_date, total_pax,
        air_ticket_pkr, total_pkr,
        agent_margin_type, agent_margin_value,
        margin_amount_pkr, markup_amount_pkr, final_total_pkr,
        makkah_hotels, madinah_hotels, transport, visa_ziyarat, additional_costs,
        notes, expiry_date, accepted_at,
        version_number, parent_quote_id, created_at, updated_at
    )
    VALUES (
        COALESCE(p_quote_id, uuid_generate_v1mc()), p_agency_id, p_customer_name, p_customer_email, p_customer_phone, p_status,
        p_departure_date, p_arrival_date, p_total_pax,
        p_air_ticket_pkr, p_total_pkr,
        p_agent_margin_type, p_agent_margin_value,
        p_margin_amount_pkr, p_markup_amount_pkr, p_final_total_pkr,
        p_makkah_hotels, p_madinah_hotels, p_transport, p_visa_ziyarat, p_additional_costs,
        p_notes, p_expiry_date, p_accepted_at,
        p_version_number, p_parent_quote_id, NOW(), NOW()
    )
    ON CONFLICT (id) DO UPDATE SET
        agency_id = EXCLUDED.agency_id,
        customer_name = EXCLUDED.customer_name,
        customer_email = EXCLUDED.customer_email,
        customer_phone = EXCLUDED.customer_phone,
        status = EXCLUDED.status,
        departure_date = EXCLUDED.departure_date,
        arrival_date = EXCLUDED.arrival_date,
        total_pax = EXCLUDED.total_pax,
        air_ticket_pkr = EXCLUDED.air_ticket_pkr,
        total_pkr = EXCLUDED.total_pkr,
        agent_margin_type = EXCLUDED.agent_margin_type,
        agent_margin_value = EXCLUDED.agent_margin_value,
        margin_amount_pkr = EXCLUDED.margin_amount_pkr,
        markup_amount_pkr = EXCLUDED.markup_amount_pkr,
        final_total_pkr = EXCLUDED.final_total_pkr,
        makkah_hotels = EXCLUDED.makkah_hotels,
        madinah_hotels = EXCLUDED.madinah_hotels,
        transport = EXCLUDED.transport,
        visa_ziyarat = EXCLUDED.visa_ziyarat,
        additional_costs = EXCLUDED.additional_costs,
        notes = EXCLUDED.notes,
        expiry_date = EXCLUDED.expiry_date,
        accepted_at = EXCLUDED.accepted_at,
        version_number = EXCLUDED.version_number,
        parent_quote_id = EXCLUDED.parent_quote_id,
        updated_at = NOW()
    RETURNING id INTO v_quote_id;
    
    RETURN v_quote_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Get top customers
CREATE OR REPLACE FUNCTION get_top_customers(p_agency_id UUID, p_limit INTEGER DEFAULT 10)
RETURNS TABLE (
    customer_name TEXT,
    customer_phone TEXT,
    quote_count INTEGER,
    total_spent DECIMAL
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        q.customer_name,
        q.customer_phone,
        COUNT(*) AS quote_count,
        SUM(q.final_total_pkr) AS total_spent
    FROM quotes q
    WHERE q.agency_id = p_agency_id
        AND q.status IN ('ACCEPTED', 'BOOKED')
    GROUP BY q.customer_name, q.customer_phone
    ORDER BY total_spent DESC
    LIMIT p_limit;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Get profitable packages
CREATE OR REPLACE FUNCTION get_profitable_packages(p_agency_id UUID, p_limit INTEGER DEFAULT 10)
RETURNS TABLE (
    package_name TEXT,
    quote_count INTEGER,
    total_revenue DECIMAL,
    avg_margin_percent DECIMAL
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        q.customer_name AS package_name,  -- Using customer_name as package identifier
        COUNT(*) AS quote_count,
        SUM(q.margin_amount_pkr) AS total_revenue,
        AVG(CASE 
            WHEN q.total_pkr > 0 THEN 
                (q.margin_amount_pkr::float / q.total_pkr::float) * 100 
            ELSE 0 
        END) AS avg_margin_percent
    FROM quotes q
    WHERE q.agency_id = p_agency_id
        AND q.status IN ('ACCEPTED', 'BOOKED')
    GROUP BY q.customer_name
    ORDER BY total_revenue DESC
    LIMIT p_limit;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

COMMENT ON FUNCTION get_agency_stats(uuid) IS 'Get agency dashboard statistics';
COMMENT ON FUNCTION sync_quote_versioned(...) IS 'Sync quote to database with conflict resolution';
COMMENT ON FUNCTION get_top_customers(uuid, integer) IS 'Get top customers by spending';
COMMENT ON FUNCTION get_profitable_packages(uuid, integer) IS 'Get most profitable packages';

-- ==========================================
-- INITIAL DATA (seeding sample hotels)
-- ==========================================

-- Insert sample hotels for Makkah and Madinah
INSERT INTO hotels (agency_id, name, location, stars, address, price_per_night, currency, is_active)
SELECT 
    (SELECT id FROM agencies LIMIT 1),
    name,
    location,
    stars,
    address,
    price_per_night,
    currency,
    true
FROM (VALUES
    ('Al Hamra Tower Hotel', 'Makkah', 4, 'King Abdulaziz Road', 15000, 'PKR'),
    ('Makkah Clock Royal Tower', 'Makkah', 5, 'King Abdulaziz Road', 25000, 'PKR'),
    ('Fath Hotel Madinah', 'Madinah', 4, 'Al Madiyah District', 12000, 'PKR'),
    ('Al Tawheel Hotel', 'Madinah', 3, 'Al Madiyah District', 8000, 'PKR')
) AS v(name, location, stars, address, price_per_night, currency)
ON CONFLICT DO NOTHING;

-- Insert sample transport options
INSERT INTO transport (agency_id, name, type, capacity, price_pkr, description, is_active)
SELECT 
    (SELECT id FROM agencies LIMIT 1),
    name,
    type,
    capacity,
    price_pkr,
    description,
    true
FROM (VALUES
    ('Toyota Hiace', 'Shared', 12, 5000, 'Shared van for group transport'),
    ('Mercedes Vito', 'Private', 6, 12000, 'Private luxury van'),
    ('Coach Bus', 'Shared', 45, 25000, 'Full-size bus for large groups')
) AS v(name, type, capacity, price_pkr, description)
ON CONFLICT DO NOTHING;

-- Insert sample visa/ziyarat options
INSERT INTO visa_ziyarat (agency_id, name, type, price_pkr, currency, is_active)
SELECT 
    (SELECT id FROM agencies LIMIT 1),
    name,
    type,
    price_pkr,
    currency,
    true
FROM (VALUES
    ('Umrah Visa', 'Visa', 25000, 'PKR'),
    ('Ziyarat Extension', 'Ziyarat', 15000, 'PKR'),
    ('Express Visa', 'Visa', 35000, 'PKR')
) AS v(name, type, price_pkr, currency)
ON CONFLICT DO NOTHING;