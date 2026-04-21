export type City = 'Makkah' | 'Madinah'
export type TransportType = 'Private' | 'Shared'
export type AgentRole = 'OWNER' | 'AGENT'
export type QuoteStatus = 'DRAFT' | 'SENT' | 'ACCEPTED' | 'BOOKED'
export type SubscriptionTier = 'BASIC' | 'PRO' | 'ENTERPRISE'

export interface Hotel {
  id: string
  name: string
  city: City
  baseRatePerNight: number
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface TransportOption {
  id: string
  type: TransportType
  route: string
  cost: number
  isActive: boolean
}

export interface VisaRate {
  id: string
  nationality: string
  fee: number
  isActive: boolean
}

export interface ZiyaratRate {
  id: string
  packageType: string
  fee: number
  isActive: boolean
}

export interface BusinessRule {
  id: string
  ruleType: string
  value: number
  isActive: boolean
  seasonStart: string | null
  seasonEnd: string | null
}

export interface Agency {
  id: string
  name: string
  email: string
  phone: string
  logo: string | null
  primaryColor: string
  subscriptionTier: SubscriptionTier
  subscriptionExpiry: string
}

export interface Agent {
  id: string
  agencyId: string
  name: string
  email: string
  role: AgentRole
  isActive: boolean
  lastLogin: string | null
}

export interface QuoteDates {
  departureDate: string
  returnDate: string
  nights: number
}

export interface QuoteHotelSelection {
  hotelId: string
  hotelName: string
  city: City
  nights: number
  ratePerNightSAR: number
  rooms: number
  totalSAR: number
}

export interface QuoteTransportSelection {
  transportOptionId: string
  type: TransportType
  route: string
  costSAR: number
}

export interface QuoteCosts {
  hotelTotalSAR: number
  transportTotalSAR: number
  visaTotalSAR: number
  ziyaratTotalSAR: number
  miscellaneousSAR: number
  totalCostSAR: number
  totalCostPKR: number
  pricePerPersonPKR: number
  totalRevenuePKR: number
}

export interface QuoteTimestamps {
  createdAt: string
  updatedAt: string
}

export interface Quote {
  id: string
  agencyId: string
  agentId: string
  agentName: string
  customerName: string
  pax: number
  sarRate: number
  dates: QuoteDates
  hotels: QuoteHotelSelection[]
  transport: QuoteTransportSelection[]
  costs: QuoteCosts
  status: QuoteStatus
  timestamps: QuoteTimestamps
}
