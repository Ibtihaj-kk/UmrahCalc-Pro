import { useEffect, useMemo, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { format, parseISO } from 'date-fns'
import { Search, X } from 'lucide-react'
import type { Quote, QuoteStatus } from '../types'
import { useAuth } from '../contexts/AuthContext'
import { mapQuote, supabase } from '../lib/supabase'

const statusOptions: Array<QuoteStatus | 'ALL'> = ['ALL', 'DRAFT', 'SENT', 'ACCEPTED', 'BOOKED']

function formatPkr(value: number) {
  return new Intl.NumberFormat('en-PK', {
    style: 'currency',
    currency: 'PKR',
    maximumFractionDigits: 0,
  }).format(value)
}

function statusBadgeClass(status: QuoteStatus) {
  return {
    DRAFT: 'bg-slate-200 text-slate-700',
    SENT: 'bg-sky-100 text-sky-700',
    ACCEPTED: 'bg-emerald-100 text-emerald-700',
    BOOKED: 'bg-violet-100 text-violet-700',
  }[status]
}

function QuoteDetailsModal({ quote, onClose }: { quote: Quote; onClose: () => void }) {
  const allHotels = [...quote.makkahHotels, ...quote.madinahHotels]

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 px-4 py-6">
      <div className="max-h-full w-full max-w-4xl overflow-y-auto rounded-3xl bg-white p-6 shadow-2xl">
        <div className="mb-6 flex items-start justify-between gap-4">
          <div>
            <h3 className="text-xl font-semibold text-slate-900">{quote.customerName}</h3>
            <p className="mt-1 text-sm text-slate-500">
              {quote.agentName} · {quote.pax} PAX · {format(parseISO(quote.createdAt), 'dd MMM yyyy')}
            </p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 text-slate-500 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="grid gap-6 md:grid-cols-2">
          <div className="rounded-2xl border border-slate-200 p-5">
            <h4 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Trip Details</h4>
            <div className="mt-4 space-y-3 text-sm text-slate-700">
              <div className="flex justify-between">
                <span>Status</span>
                <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusBadgeClass(quote.status)}`}>
                  {quote.status}
                </span>
              </div>
              <div className="flex justify-between">
                <span>Departure</span>
                <span>{format(parseISO(quote.departureDate), 'dd MMM yyyy')}</span>
              </div>
              <div className="flex justify-between">
                <span>Return</span>
                <span>{format(parseISO(quote.returnDate), 'dd MMM yyyy')}</span>
              </div>
              <div className="flex justify-between">
                <span>SAR Rate</span>
                <span>{quote.sarRate.toFixed(2)}</span>
              </div>
              <div className="flex justify-between">
                <span>PAX Count</span>
                <span>{quote.pax}</span>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-slate-200 p-5">
            <h4 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Financial Summary</h4>
            <div className="mt-4 space-y-3 text-sm text-slate-700">
              <div className="flex justify-between">
                <span>Hotel Total</span>
                <span>{quote.hotelTotalSar.toFixed(0)} SAR</span>
              </div>
              <div className="flex justify-between">
                <span>Transport Total</span>
                <span>{quote.transportTotalSar.toFixed(0)} SAR</span>
              </div>
              <div className="flex justify-between">
                <span>Visa Total</span>
                <span>{quote.visaTotalSar.toFixed(0)} SAR</span>
              </div>
              <div className="flex justify-between">
                <span>Ziyarat Total</span>
                <span>{quote.ziyaratTotalSar.toFixed(0)} SAR</span>
              </div>
              <div className="flex justify-between">
                <span>Base Cost</span>
                <span>{formatPkr(quote.totalCostPkr)}</span>
              </div>
              <div className="flex justify-between text-base font-semibold text-slate-900">
                <span>Client Price</span>
                <span>{formatPkr(quote.grandTotalPkr)}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="mt-6 grid gap-6 md:grid-cols-2">
          <div className="rounded-2xl border border-slate-200 p-5">
            <h4 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Hotels</h4>
            <div className="mt-4 space-y-3">
              {allHotels.map((hotel, index) => (
                <div key={`${quote.id}-hotel-${index}`} className="rounded-2xl bg-slate-50 p-4 text-sm text-slate-700">
                  <div className="flex items-center justify-between">
                    <span className="font-semibold text-slate-900">{hotel.hotelName}</span>
                    <span className="text-xs uppercase text-slate-500 font-bold">{hotel.city}</span>
                  </div>
                  <div className="mt-2 flex items-center justify-between">
                    <span>
                      {hotel.nights} nights · {hotel.rooms} rooms
                    </span>
                    <span>{hotel.totalSAR.toFixed(0)} SAR</span>
                  </div>
                </div>
              ))}
              {!allHotels.length && <p className="text-sm text-slate-400 italic">No hotels selected</p>}
            </div>
          </div>

          <div className="rounded-2xl border border-slate-200 p-5">
            <h4 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Transport</h4>
            <div className="mt-4 space-y-3">
              {quote.transports.map((transport, index) => (
                <div key={`${quote.id}-transport-${index}`} className="rounded-2xl bg-slate-50 p-4 text-sm text-slate-700">
                  <div className="flex items-center justify-between">
                    <span className="font-semibold text-slate-900">{transport.route}</span>
                    <span className="text-xs uppercase text-slate-500 font-bold">{transport.type}</span>
                  </div>
                  <div className="mt-2 flex items-center justify-between">
                    <span>Transfer charge</span>
                    <span>{transport.costSAR.toFixed(0)} SAR</span>
                  </div>
                </div>
              ))}
              {!quote.transports.length && <p className="text-sm text-slate-400 italic">No transport selected</p>}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default function Quotes() {
  const { user } = useAuth()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState<QuoteStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(1)
  const [selectedQuote, setSelectedQuote] = useState<Quote | null>(null)
  const agencyId = user?.agencyId
  const searchValue = search.trim()

  const quotesQuery = useQuery({
    queryKey: ['quotes', agencyId, status, searchValue],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      let query = supabase.from('quotes').select('*').eq('agency_id', agencyId)

      if (status !== 'ALL') {
        query = query.eq('status', status)
      }

      if (searchValue) {
        query = query.ilike('customer_name', `%${searchValue}%`)
      }

      const { data, error } = await query.order('created_at', { ascending: false })

      if (error) {
        throw error
      }

      return (data ?? []).map(mapQuote)
    },
  })

  useEffect(() => {
    const channel = supabase
      .channel('quotes')
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'quotes' },
        () => {
          void quotesQuery.refetch()
        }
      )
      .subscribe()

    return () => {
      void supabase.removeChannel(channel)
    }
  }, [])

  const filteredQuotes = useMemo(
    () =>
      [...(quotesQuery.data ?? [])].sort(
        (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
      ),
    [quotesQuery.data]
  )

  const itemsPerPage = 10
  const totalPages = Math.max(1, Math.ceil(filteredQuotes.length / itemsPerPage))
  const currentPage = Math.min(page, totalPages)
  const paginatedQuotes = filteredQuotes.slice((currentPage - 1) * itemsPerPage, currentPage * itemsPerPage)

  return (
    <div className="space-y-6">
      <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Quotes</h2>
            <p className="mt-1 text-sm text-slate-500">Read-only access to agency quotes and pricing outcomes.</p>
          </div>
          <div className="flex flex-col gap-3 sm:flex-row">
            <label className="relative">
              <Search className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value)
                  setPage(1)
                }}
                placeholder="Search customer"
                className="w-full rounded-xl border border-slate-200 py-3 pl-11 pr-4 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100 sm:w-64"
              />
            </label>
            <select
              value={status}
              onChange={(event) => {
                setStatus(event.target.value as QuoteStatus | 'ALL')
                setPage(1)
              }}
              className="rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            >
              {statusOptions.map((option) => (
                <option key={option} value={option}>
                  {option === 'ALL' ? 'All Statuses' : option}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-card">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Customer</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Agent</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">PAX</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Total PKR</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Status</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Date</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {paginatedQuotes.map((quote) => (
                <tr
                  key={quote.id}
                  onClick={() => setSelectedQuote(quote)}
                  className="cursor-pointer transition hover:bg-slate-50"
                >
                  <td className="px-6 py-4 text-sm font-medium text-slate-900">{quote.customerName}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{quote.agentName}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{quote.pax}</td>
                  <td className="px-6 py-4 text-sm text-slate-600 font-semibold">{formatPkr(quote.grandTotalPkr)}</td>
                  <td className="px-6 py-4">
                    <span className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${statusBadgeClass(quote.status)}`}>
                      {quote.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-sm text-slate-600">
                    {format(parseISO(quote.createdAt), 'dd MMM yyyy')}
                  </td>
                </tr>
              ))}
              {!paginatedQuotes.length ? (
                <tr>
                  <td colSpan={6} className="px-6 py-10 text-center text-sm text-slate-500">
                    No quotes found for the selected filters.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>

        <div className="flex flex-col gap-3 border-t border-slate-200 px-6 py-4 sm:flex-row sm:items-center sm:justify-between">
          <p className="text-sm text-slate-500">
            Showing {(currentPage - 1) * itemsPerPage + (paginatedQuotes.length ? 1 : 0)}-
            {(currentPage - 1) * itemsPerPage + paginatedQuotes.length} of {filteredQuotes.length}
          </p>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setPage((value) => Math.max(1, value - 1))}
              disabled={currentPage === 1}
              className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
            >
              Previous
            </button>
            <span className="text-sm font-medium text-slate-700">
              Page {currentPage} / {totalPages}
            </span>
            <button
              type="button"
              onClick={() => setPage((value) => Math.min(totalPages, value + 1))}
              disabled={currentPage === totalPages}
              className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
            >
              Next
            </button>
          </div>
        </div>
      </div>

      {selectedQuote ? <QuoteDetailsModal quote={selectedQuote} onClose={() => setSelectedQuote(null)} /> : null}
    </div>
  )
}
