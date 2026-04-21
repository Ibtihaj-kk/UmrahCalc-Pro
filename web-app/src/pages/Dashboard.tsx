import { useEffect, useMemo } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { format, parseISO, startOfMonth, subMonths } from 'date-fns'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import { Building2, CarFront, FileText, Wallet } from 'lucide-react'
import type { QuoteStatus } from '../types'
import { useAuth } from '../contexts/AuthContext'
import { mapAgencyStats, mapQuote, supabase } from '../lib/supabase'

const statusPalette: Record<QuoteStatus, string> = {
  DRAFT: '#94a3b8',
  SENT: '#3b82f6',
  ACCEPTED: '#22c55e',
  BOOKED: '#8b5cf6',
}

function formatPkr(value: number) {
  return new Intl.NumberFormat('en-PK', {
    style: 'currency',
    currency: 'PKR',
    maximumFractionDigits: 0,
  }).format(value)
}

const statCardClasses =
  'rounded-3xl border border-slate-200 bg-white p-6 shadow-card transition hover:-translate-y-0.5 hover:shadow-lg'

export default function Dashboard() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId
  const statsQuery = useQuery({
    queryKey: ['agency-stats', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.rpc('get_agency_stats', { agency_uuid: agencyId })

      if (error) {
        throw error
      }

      const row = Array.isArray(data) ? (data[0] as Record<string, unknown> | undefined) : (data as Record<string, unknown> | null)
      return mapAgencyStats(row ?? null)
    },
  })
  const quotesQuery = useQuery({
    queryKey: ['dashboard-quotes', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase
        .from('quotes')
        .select('*')
        .eq('agency_id', agencyId)
        .order('created_at', { ascending: false })

      if (error) {
        throw error
      }

      return (data ?? []).map(mapQuote)
    },
  })

  useEffect(() => {
    if (!agencyId) {
      return
    }

    const channel = supabase
      .channel(`dashboard-quotes-${agencyId}`)
      .on(
        'postgres_changes',
        {
          event: '*',
          schema: 'public',
          table: 'quotes',
          filter: `agency_id=eq.${agencyId}`,
        },
        () => {
          void queryClient.invalidateQueries({ queryKey: ['dashboard-quotes', agencyId] })
          void queryClient.invalidateQueries({ queryKey: ['agency-stats', agencyId] })
        }
      )
      .subscribe()

    return () => {
      void supabase.removeChannel(channel)
    }
  }, [agencyId, queryClient])

  const isLoading = statsQuery.isLoading || quotesQuery.isLoading

  const monthlyQuoteData = useMemo(() => {
    const quotes = quotesQuery.data ?? []

    return Array.from({ length: 6 }, (_, index) => {
      const monthDate = startOfMonth(subMonths(new Date(), 5 - index))
      const label = format(monthDate, 'MMM')
      const totalQuotes = quotes.filter((quote) => {
        const quoteMonth = startOfMonth(parseISO(quote.timestamps.createdAt))
        return quoteMonth.getTime() === monthDate.getTime()
      }).length

      return {
        month: label,
        quotes: totalQuotes,
      }
    })
  }, [quotesQuery.data])

  const statusData = useMemo(() => {
    const quotes = quotesQuery.data ?? []
    return (Object.keys(statusPalette) as QuoteStatus[]).map((status) => ({
      name: status,
      value: quotes.filter((quote) => quote.status === status).length,
      color: statusPalette[status],
    }))
  }, [quotesQuery.data])

  const revenue = useMemo(
    () => (quotesQuery.data ?? []).reduce((sum, quote) => sum + quote.costs.totalRevenuePKR, 0),
    [quotesQuery.data]
  )

  if (isLoading) {
    return (
      <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
        {Array.from({ length: 4 }, (_, index) => (
          <div key={index} className={`${statCardClasses} h-32 animate-pulse bg-slate-100`} />
        ))}
      </div>
    )
  }

  return (
    <div className="space-y-8">
      <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
        <div className={statCardClasses}>
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-slate-500">Total Hotels</span>
            <div className="rounded-2xl bg-primary-50 p-3 text-primary-700">
              <Building2 className="h-5 w-5" />
            </div>
          </div>
          <p className="mt-6 text-3xl font-bold text-slate-900">{statsQuery.data?.totalHotels ?? 0}</p>
        </div>

        <div className={statCardClasses}>
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-slate-500">Transport Options</span>
            <div className="rounded-2xl bg-sky-50 p-3 text-sky-700">
              <CarFront className="h-5 w-5" />
            </div>
          </div>
          <p className="mt-6 text-3xl font-bold text-slate-900">{statsQuery.data?.totalTransportOptions ?? 0}</p>
        </div>

        <div className={statCardClasses}>
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-slate-500">Total Quotes</span>
            <div className="rounded-2xl bg-violet-50 p-3 text-violet-700">
              <FileText className="h-5 w-5" />
            </div>
          </div>
          <p className="mt-6 text-3xl font-bold text-slate-900">{statsQuery.data?.totalQuotes ?? 0}</p>
        </div>

        <div className={statCardClasses}>
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-slate-500">Total Revenue</span>
            <div className="rounded-2xl bg-amber-50 p-3 text-amber-600">
              <Wallet className="h-5 w-5" />
            </div>
          </div>
          <p className="mt-6 text-2xl font-bold text-slate-900">{formatPkr(statsQuery.data?.totalRevenuePKR ?? revenue)}</p>
        </div>
      </div>

      <div className="grid gap-6 xl:grid-cols-[2fr,1fr]">
        <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-slate-900">Quotes by Month</h3>
            <p className="mt-1 text-sm text-slate-500">Last six months of quote creation activity.</p>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={monthlyQuoteData}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                <XAxis dataKey="month" tickLine={false} axisLine={false} />
                <YAxis allowDecimals={false} tickLine={false} axisLine={false} />
                <Tooltip />
                <Bar dataKey="quotes" radius={[10, 10, 0, 0]} fill="#15803d" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-slate-900">Status Distribution</h3>
            <p className="mt-1 text-sm text-slate-500">Live mix of current quote pipeline statuses.</p>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={statusData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={4}>
                  {statusData.map((entry) => (
                    <Cell key={entry.name} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="mt-4 grid gap-3">
            {statusData.map((item) => (
              <div key={item.name} className="flex items-center justify-between rounded-2xl bg-slate-50 px-4 py-3">
                <div className="flex items-center gap-3">
                  <span className="h-3 w-3 rounded-full" style={{ backgroundColor: item.color }} />
                  <span className="text-sm font-medium text-slate-700">{item.name}</span>
                </div>
                <span className="text-sm font-semibold text-slate-900">{item.value}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
