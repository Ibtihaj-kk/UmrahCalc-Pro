-- Supabase SQL Migration: 002_user_trigger.sql
-- Fix: Auto-create agency and agent record on signup
-- Corrected to match Sql_schema.md exactly

-- Function to handle new user signups
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
DECLARE
    new_agency_id UUID;
    v_name TEXT;
BEGIN
    -- Extract name from metadata if provided during signup, fallback to email prefix
    v_name := COALESCE(
        NEW.raw_user_meta_data->>'display_name',
        NEW.raw_user_meta_data->>'full_name',
        split_part(NEW.email, '@', 1)
    );

    -- 1. Create a new agency for this user
    -- Table: agencies
    -- Columns from Sql_schema.md: name, email, created_at, updated_at
    -- Note: created_by column does not exist in the provided schema.
    INSERT INTO public.agencies (
        name, 
        email, 
        created_at, 
        updated_at,
        sar_to_pkr_rate,
        auto_sync_currency
    )
    VALUES (
        v_name || '''s Agency', 
        NEW.email, 
        NOW(), 
        NOW(),
        0.0,
        true
    )
    RETURNING id INTO new_agency_id;

    -- 2. Create the agent record linked to the new agency
    -- Table: agents
    -- Columns from Sql_schema.md: id, agency_id, email, name, role, is_active, created_at
    -- Note: updated_at column does not exist in the agents schema.
    INSERT INTO public.agents (
        id, 
        agency_id, 
        email, 
        name, 
        role,
        is_active,
        created_at
    )
    VALUES (
        NEW.id, 
        new_agency_id, 
        NEW.email, 
        v_name, 
        'owner',
        true,
        NOW()
    );

    RETURN NEW;
EXCEPTION
    WHEN OTHERS THEN
        -- Raising exception will roll back the auth.users insert so no dangling accounts exist.
        RAISE EXCEPTION 'Failed to create agency and agent profile: %', SQLERRM;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Trigger to run after insert on auth.users
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();
