import { supabase, mapQuote, mapAgency, mapAgent, mapHotel, mapTransportOption } from './supabase'
import type { Quote, Agency, Agent, Hotel, TransportOption } from '../types'

export const api = {
  // --- Quotes ---
  async getQuotes(): Promise<Quote[]> {
    const { data, error } = await supabase
      .from('quotes')
      .select('*')
      .order('created_at', { ascending: false })
    
    if (error) throw error
    return (data || []).map(mapQuote)
  },

  async getQuoteById(id: string): Promise<Quote | null> {
    const { data, error } = await supabase
      .from('quotes')
      .select('*')
      .eq('id', id)
      .single()
    
    if (error) throw error
    return data ? mapQuote(data) : null
  },

  async calculateQuote(quoteData: Partial<Quote>): Promise<any> {
    const { data, error } = await supabase.rpc('calculate_quote_totals', {
      quote_data: quoteData
    })
    
    if (error) throw error
    return data
  },

  async saveQuote(quote: Partial<Quote>): Promise<Quote> {
    const { data, error } = await supabase
      .from('quotes')
      .upsert(quote)
      .select()
      .single()
    
    if (error) throw error
    return mapQuote(data)
  },

  // --- Agency & Billing ---
  async getMyAgency(): Promise<Agency | null> {
    const { data: { user } } = await supabase.auth.getUser()
    if (!user) return null

    const { data: agent } = await supabase
      .from('agents')
      .select('agency_id')
      .eq('id', user.id)
      .single()

    if (!agent) return null

    const { data, error } = await supabase
      .from('agencies')
      .select('*')
      .eq('id', agent.agency_id)
      .single()

    if (error) throw error
    return data ? mapAgency(data) : null
  },

  async createStripeCheckout(agencyId: string, planId: string): Promise<string> {
    const { data, error } = await supabase.functions.invoke('stripe-checkout', {
      body: {
        agencyId,
        planId,
        successUrl: `${window.location.origin}/settings?session_id={CHECKOUT_SESSION_ID}`,
        cancelUrl: `${window.location.origin}/settings`,
      }
    })

    if (error) throw error
    return data.url
  },

  // --- Inventory ---
  async getHotels(): Promise<Hotel[]> {
    const { data, error } = await supabase
      .from('hotels')
      .select('*')
      .eq('is_active', true)
    
    if (error) throw error
    return (data || []).map(mapHotel)
  },

  async getTransportOptions(): Promise<TransportOption[]> {
    const { data, error } = await supabase
      .from('transport_options')
      .select('*')
      .eq('is_active', true)
    
    if (error) throw error
    return (data || []).map(mapTransportOption)
  }
}
