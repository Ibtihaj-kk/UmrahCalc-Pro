import { createClient } from '@supabase/supabase-js'
import type { Agency, Agent, Hotel, Quote, QuoteStatus, TransportOption, VisaRate, ZiyaratRate } from '../types'

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL ?? ''
const supabaseAnonKey = import.meta.env.VITE_SUPABASE_ANON_KEY ?? ''

export const supabase = createClient(supabaseUrl, supabaseAnonKey)

type Row = Record<string, unknown>

function asString(value: unknown, fallback = ''): string {
  return typeof value === 'string' ? value : fallback
}

function asNumber(value: unknown, fallback = 0): number {
  if (typeof value === 'number' && Number.isFinite(value)) {
    return value
  }

  if (typeof value === 'string') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) {
      return parsed
    }
  }

  return fallback
}

function asBoolean(value: unknown, fallback = false): boolean {
  if (typeof value === 'boolean') {
    return value
  }

  if (typeof value === 'string') {
    if (value.toLowerCase() === 'true') return true
    if (value.toLowerCase() === 'false') return false
  }

  return fallback
}

function asRecord(value: unknown): Row {
  if (typeof value === 'object' && value !== null && !Array.isArray(value)) {
    return value as Row
  }

  if (typeof value === 'string') {
    try {
      const parsed = JSON.parse(value) as unknown
      if (typeof parsed === 'object' && parsed !== null && !Array.isArray(parsed)) {
        return parsed as Row
      }
    } catch {
      return {}
    }
  }

  return {}
}

function asArray(value: unknown): unknown[] {
  if (Array.isArray(value)) {
    return value
  }

  if (typeof value === 'string') {
    try {
      const parsed = JSON.parse(value) as unknown
      return Array.isArray(parsed) ? parsed : []
    } catch {
      return []
    }
  }

  return []
}

function first(row: Row, ...keys: string[]) {
  for (const key of keys) {
    if (key in row && row[key] !== undefined && row[key] !== null) {
      return row[key]
    }
  }
  return undefined
}

function mapCity(value: unknown): Hotel['city'] {
  return asString(value) === 'Madinah' ? 'Madinah' : 'Makkah'
}

function mapTransportType(value: unknown): TransportOption['type'] {
  return asString(value) === 'Shared' ? 'Shared' : 'Private'
}

function mapQuoteStatus(value: unknown): QuoteStatus {
  const status = asString(value).toUpperCase()
  if (status === 'SENT' || status === 'ACCEPTED' || status === 'BOOKED') {
    return status
  }
  return 'DRAFT'
}

export function mapAgency(row: Row): Agency {
  return {
    id: asString(first(row, 'id')),
    name: asString(first(row, 'name')),
    email: asString(first(row, 'email')),
    phone: asString(first(row, 'phone')),
    logo: first(row, 'logo') ? asString(first(row, 'logo')) : null,
    primaryColor: asString(first(row, 'primary_color', 'primaryColor'), '#16a34a'),
    subscriptionTier: (asString(first(row, 'subscription_tier', 'subscriptionTier'), 'PRO') || 'PRO') as Agency['subscriptionTier'],
    subscriptionExpiry: asString(first(row, 'subscription_expiry', 'subscriptionExpiry')),
  }
}

export function mapAgent(row: Row): Agent {
  return {
    id: asString(first(row, 'id')),
    agencyId: asString(first(row, 'agency_id', 'agencyId')),
    name: asString(first(row, 'name')),
    email: asString(first(row, 'email')),
    role: (asString(first(row, 'role'), 'AGENT').toUpperCase() === 'OWNER' ? 'OWNER' : 'AGENT') as Agent['role'],
    isActive: asBoolean(first(row, 'is_active', 'isActive'), true),
    lastLogin: first(row, 'last_login', 'lastLogin') ? asString(first(row, 'last_login', 'lastLogin')) : null,
  }
}

export function mapHotel(row: Row): Hotel {
  const createdAt = asString(first(row, 'created_at', 'createdAt'), new Date().toISOString())
  const updatedAt = asString(first(row, 'updated_at', 'updatedAt'), createdAt)

  return {
    id: asString(first(row, 'id')),
    name: asString(first(row, 'name')),
    city: mapCity(first(row, 'city')),
    baseRatePerNight: asNumber(first(row, 'base_rate_per_night', 'baseRatePerNight')),
    isActive: asBoolean(first(row, 'is_active', 'isActive'), true),
    createdAt,
    updatedAt,
  }
}

export function mapTransportOption(row: Row): TransportOption {
  return {
    id: asString(first(row, 'id')),
    type: mapTransportType(first(row, 'type')),
    route: asString(first(row, 'route')),
    cost: asNumber(first(row, 'cost')),
    isActive: asBoolean(first(row, 'is_active', 'isActive'), true),
  }
}

export function mapVisaRate(row: Row): VisaRate {
  return {
    id: asString(first(row, 'id')),
    nationality: asString(first(row, 'nationality')),
    fee: asNumber(first(row, 'fee')),
    isActive: asBoolean(first(row, 'is_active', 'isActive'), true),
  }
}

export function mapZiyaratRate(row: Row): ZiyaratRate {
  return {
    id: asString(first(row, 'id')),
    packageType: asString(first(row, 'package_type', 'packageType')),
    fee: asNumber(first(row, 'fee')),
    isActive: asBoolean(first(row, 'is_active', 'isActive'), true),
  }
}

export function mapQuote(row: Row): Quote {
  const dates = asRecord(first(row, 'dates'))
  const costs = asRecord(first(row, 'costs'))
  const timestamps = asRecord(first(row, 'timestamps'))

  const createdAt =
    asString(first(timestamps, 'createdAt', 'created_at')) ||
    asString(first(row, 'created_at', 'createdAt')) ||
    new Date().toISOString()

  const updatedAt =
    asString(first(timestamps, 'updatedAt', 'updated_at')) ||
    asString(first(row, 'updated_at', 'updatedAt')) ||
    createdAt

  return {
    id: asString(first(row, 'id')),
    agencyId: asString(first(row, 'agency_id', 'agencyId')),
    agentId: asString(first(row, 'agent_id', 'agentId')),
    agentName: asString(first(row, 'agent_name', 'agentName')),
    customerName: asString(first(row, 'customer_name', 'customerName')),
    pax: asNumber(first(row, 'pax')),
    sarRate: asNumber(first(row, 'sar_rate', 'sarRate')),
    dates: {
      departureDate: asString(first(dates, 'departureDate', 'departure_date')),
      returnDate: asString(first(dates, 'returnDate', 'return_date')),
      nights: asNumber(first(dates, 'nights')),
    },
    hotels: asArray(first(row, 'hotels')).map((hotel) => {
      const item = asRecord(hotel)
      return {
        hotelId: asString(first(item, 'hotelId', 'hotel_id')),
        hotelName: asString(first(item, 'hotelName', 'hotel_name')),
        city: mapCity(first(item, 'city')),
        nights: asNumber(first(item, 'nights')),
        ratePerNightSAR: asNumber(first(item, 'ratePerNightSAR', 'rate_per_night_sar')),
        rooms: asNumber(first(item, 'rooms')),
        totalSAR: asNumber(first(item, 'totalSAR', 'total_sar')),
      }
    }),
    transport: asArray(first(row, 'transport')).map((transport) => {
      const item = asRecord(transport)
      return {
        transportOptionId: asString(first(item, 'transportOptionId', 'transport_option_id')),
        type: mapTransportType(first(item, 'type')),
        route: asString(first(item, 'route')),
        costSAR: asNumber(first(item, 'costSAR', 'cost_sar')),
      }
    }),
    costs: {
      hotelTotalSAR: asNumber(first(costs, 'hotelTotalSAR', 'hotel_total_sar')),
      transportTotalSAR: asNumber(first(costs, 'transportTotalSAR', 'transport_total_sar')),
      visaTotalSAR: asNumber(first(costs, 'visaTotalSAR', 'visa_total_sar')),
      ziyaratTotalSAR: asNumber(first(costs, 'ziyaratTotalSAR', 'ziyarat_total_sar')),
      miscellaneousSAR: asNumber(first(costs, 'miscellaneousSAR', 'miscellaneous_sar')),
      totalCostSAR: asNumber(first(costs, 'totalCostSAR', 'total_cost_sar')),
      totalCostPKR: asNumber(first(costs, 'totalCostPKR', 'total_cost_pkr')),
      pricePerPersonPKR: asNumber(first(costs, 'pricePerPersonPKR', 'price_per_person_pkr')),
      totalRevenuePKR: asNumber(first(costs, 'totalRevenuePKR', 'total_revenue_pkr', 'totalRevenue')),
    },
    status: mapQuoteStatus(first(row, 'status')),
    timestamps: {
      createdAt,
      updatedAt,
    },
  }
}

export function mapAgencyStats(row: Row | null) {
  return {
    totalHotels: asNumber(row ? first(row, 'total_hotels', 'hotel_count', 'hotels_count', 'totalHotels') : undefined),
    totalTransportOptions: asNumber(
      row ? first(row, 'total_transport_options', 'transport_count', 'transport_options_count', 'totalTransportOptions') : undefined
    ),
    totalQuotes: asNumber(row ? first(row, 'total_quotes', 'quote_count', 'quotes_count', 'totalQuotes') : undefined),
    totalRevenuePKR: asNumber(
      row ? first(row, 'total_revenue_pkr', 'revenue_pkr', 'totalRevenuePKR', 'total_revenue') : undefined
    ),
  }
}
