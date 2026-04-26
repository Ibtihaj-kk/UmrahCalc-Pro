export type City = 'MAKKAH' | 'MADINAH'
export type TransportType = 'PRIVATE' | 'SHARED'
export type AgentRole = 'OWNER' | 'AGENT'
export type QuoteStatus = 'DRAFT' | 'SENT' | 'ACCEPTED' | 'BOOKED' | 'EXPIRED'
export type SubscriptionTier = 'BASIC' | 'PRO' | 'ENTERPRISE'
export type MarginType = 'PERCENTAGE' | 'FIXED'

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
  subscriptionStatus: 'active' | 'trial' | 'expired' | 'past_due'
  stripeCustomerId?: string
  sarToPkrRate?: number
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

export interface QuoteHotelItem {
  hotelId: string
  hotelName: string
  city: City
  nights: number
  ratePerNightSAR: number
  rooms: number
  totalSAR: number
}

export interface QuoteTransportItem {
  transportOptionId: string
  type: TransportType
  route: string
  costSAR: number
}

export interface Quote {
  id: string
  agencyId: string
  agentId: string
  agentName: string
  versionNumber: number
  
  // Customer
  customerName: string
  customerEmail?: string
  customerPhone?: string
  customerNotes?: string
  
  // Travel
  pax: number
  sarRate: number
  departureDate: string
  returnDate: string
  
  // Items
  makkahHotels: QuoteHotelItem[]
  madinahHotels: QuoteHotelItem[]
  transports: QuoteTransportItem[]
  
  // Calculations (Flat)
  ticketPkr: number
  visaSar: number
  ziyaratSar: number
  
  hotelTotalSar: number
  transportTotalSar: number
  visaTotalSar: number
  ziyaratTotalSar: number
  totalCostSar: number
  totalCostPkr: number
  pricePerPersonPkr: number
  agentMarginType: MarginType
  agentMarginValue: number
  grandTotalPkr: number
  
  status: QuoteStatus
  createdAt: string
  updatedAt: string
  acceptedAt?: string
}
