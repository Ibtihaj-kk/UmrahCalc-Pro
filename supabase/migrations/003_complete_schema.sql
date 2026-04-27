-- ==========================================
-- 1. DROP EXISTING TABLES AND FUNCTIONS
-- ==========================================
DROP TABLE IF EXISTS public.quotes CASCADE;
DROP TABLE IF EXISTS public.hotels CASCADE;
DROP TABLE IF EXISTS public.transport_options CASCADE;
DROP TABLE IF EXISTS public.visa_rates CASCADE;
DROP TABLE IF EXISTS public.ziyarat_rates CASCADE;
DROP TABLE IF EXISTS public.agents CASCADE;
DROP TABLE IF EXISTS public.agencies CASCADE;

DROP FUNCTION IF EXISTS public.get_user_agency_id() CASCADE;

-- ==========================================
-- 2. CREATE TABLES
-- ==========================================

CREATE TABLE public.agencies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    phone TEXT,
    subscription_status TEXT,
    subscription_tier TEXT,
    subscription_expiry TIMESTAMPTZ,
    trial_start TIMESTAMPTZ,
    stripe_customer_id TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    stripe_subscription_id TEXT,
    stripe_plan_id TEXT,
    sar_to_pkr_rate NUMERIC DEFAULT 0.0,
    auto_sync_currency BOOLEAN DEFAULT true
);

CREATE TABLE public.agents (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    role TEXT DEFAULT 'agent',
    is_active BOOLEAN DEFAULT true,
    last_login TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE public.hotels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    city TEXT,
    base_rate NUMERIC,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE public.quotes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    agent_id UUID REFERENCES public.agents(id) ON DELETE SET NULL,
    agent_name TEXT,
    version_number INT4 DEFAULT 1,
    customer_name TEXT,
    customer_email TEXT,
    customer_phone TEXT,
    customer_notes TEXT,
    pax INT4 DEFAULT 1,
    sar_rate NUMERIC,
    departure_date TIMESTAMPTZ,
    return_date TIMESTAMPTZ,
    makkah_hotels JSONB,
    madinah_hotels JSONB,
    transports JSONB,
    ticket_pkr NUMERIC DEFAULT 0,
    visa_sar NUMERIC DEFAULT 0,
    ziyarat_sar NUMERIC DEFAULT 0,
    hotel_total_sar NUMERIC DEFAULT 0,
    transport_total_sar NUMERIC DEFAULT 0,
    visa_total_sar NUMERIC DEFAULT 0,
    ziyarat_total_sar NUMERIC DEFAULT 0,
    total_cost_sar NUMERIC DEFAULT 0,
    total_cost_pkr NUMERIC DEFAULT 0,
    price_per_person_pkr NUMERIC DEFAULT 0,
    agent_margin_type TEXT,
    agent_margin_value NUMERIC DEFAULT 0,
    grand_total_pkr NUMERIC DEFAULT 0,
    status TEXT DEFAULT 'draft',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    accepted_at TIMESTAMPTZ
);

CREATE TABLE public.transport_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    type TEXT,
    route TEXT,
    cost NUMERIC,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE public.visa_rates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    nationality TEXT,
    fee NUMERIC,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE public.ziyarat_rates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES public.agencies(id) ON DELETE CASCADE,
    package_type TEXT,
    fee NUMERIC,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ==========================================
-- 3. ROW LEVEL SECURITY (RLS) SETUP
-- ==========================================

-- Enable RLS on all tables
ALTER TABLE public.agencies ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.agents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.hotels ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.quotes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.transport_options ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.visa_rates ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.ziyarat_rates ENABLE ROW LEVEL SECURITY;

-- Helper function to get the current user's agency_id securely
-- SECURITY DEFINER allows this function to bypass RLS to read the agents table without infinite recursion.
CREATE OR REPLACE FUNCTION public.get_user_agency_id()
RETURNS uuid AS $$
    SELECT agency_id FROM public.agents WHERE id = auth.uid();
$$ LANGUAGE sql SECURITY DEFINER STABLE;

-- ------------------------------------------
-- Agencies Policies
-- ------------------------------------------
CREATE POLICY "Agents can view their own agency" 
ON public.agencies FOR SELECT 
USING (id = public.get_user_agency_id());

CREATE POLICY "Agents can update their own agency" 
ON public.agencies FOR UPDATE 
USING (id = public.get_user_agency_id());

-- ------------------------------------------
-- Agents Policies
-- ------------------------------------------
CREATE POLICY "Agents can view other agents in their agency" 
ON public.agents FOR SELECT 
USING (agency_id = public.get_user_agency_id());

CREATE POLICY "Agents can update their own profile" 
ON public.agents FOR UPDATE 
USING (id = auth.uid());

-- ------------------------------------------
-- Shared Helper for common agency tables
-- (Applies to hotels, quotes, transport_options, visa_rates, ziyarat_rates)
-- ------------------------------------------

-- Hotels
CREATE POLICY "Agency users can view hotels" ON public.hotels FOR SELECT USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can insert hotels" ON public.hotels FOR INSERT WITH CHECK (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can update hotels" ON public.hotels FOR UPDATE USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can delete hotels" ON public.hotels FOR DELETE USING (agency_id = public.get_user_agency_id());

-- Quotes
CREATE POLICY "Agency users can view quotes" ON public.quotes FOR SELECT USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can insert quotes" ON public.quotes FOR INSERT WITH CHECK (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can update quotes" ON public.quotes FOR UPDATE USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can delete quotes" ON public.quotes FOR DELETE USING (agency_id = public.get_user_agency_id());

-- Transport Options
CREATE POLICY "Agency users can view transport" ON public.transport_options FOR SELECT USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can insert transport" ON public.transport_options FOR INSERT WITH CHECK (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can update transport" ON public.transport_options FOR UPDATE USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can delete transport" ON public.transport_options FOR DELETE USING (agency_id = public.get_user_agency_id());

-- Visa Rates
CREATE POLICY "Agency users can view visa rates" ON public.visa_rates FOR SELECT USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can insert visa rates" ON public.visa_rates FOR INSERT WITH CHECK (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can update visa rates" ON public.visa_rates FOR UPDATE USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can delete visa rates" ON public.visa_rates FOR DELETE USING (agency_id = public.get_user_agency_id());

-- Ziyarat Rates
CREATE POLICY "Agency users can view ziyarat rates" ON public.ziyarat_rates FOR SELECT USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can insert ziyarat rates" ON public.ziyarat_rates FOR INSERT WITH CHECK (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can update ziyarat rates" ON public.ziyarat_rates FOR UPDATE USING (agency_id = public.get_user_agency_id());
CREATE POLICY "Agency users can delete ziyarat rates" ON public.ziyarat_rates FOR DELETE USING (agency_id = public.get_user_agency_id());
