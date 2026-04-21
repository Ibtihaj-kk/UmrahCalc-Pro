import { useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Save } from 'lucide-react'
import { useAuth } from '../contexts/AuthContext'
import { mapVisaRate, mapZiyaratRate, supabase } from '../lib/supabase'

function formatSar(value: number) {
  return new Intl.NumberFormat('en-SA', {
    style: 'currency',
    currency: 'SAR',
    maximumFractionDigits: 0,
  }).format(value)
}

export default function VisaZiyarat() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId
  const visaQuery = useQuery({
    queryKey: ['visaRates', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('visa_rates').select('*').eq('agency_id', agencyId)

      if (error) {
        throw error
      }

      return (data ?? []).map(mapVisaRate)
    },
  })
  const ziyaratQuery = useQuery({
    queryKey: ['ziyaratRates', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('ziyarat_rates').select('*').eq('agency_id', agencyId)

      if (error) {
        throw error
      }

      return (data ?? []).map(mapZiyaratRate)
    },
  })

  const [visaValues, setVisaValues] = useState<Record<string, number>>({})
  const [ziyaratValues, setZiyaratValues] = useState<Record<string, number>>({})

  const visaMutation = useMutation({
    mutationFn: async ({ id, fee }: { id: string; fee: number }) => {
      const { data, error } = await supabase
        .from('visa_rates')
        .update({ fee })
        .eq('id', id)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapVisaRate(data)
    },
    onSuccess: (_, variables) => {
      setVisaValues((current) => {
        const next = { ...current }
        delete next[variables.id]
        return next
      })
      void queryClient.invalidateQueries({ queryKey: ['visaRates', agencyId] })
    },
  })

  const ziyaratMutation = useMutation({
    mutationFn: async ({ id, fee }: { id: string; fee: number }) => {
      const { data, error } = await supabase
        .from('ziyarat_rates')
        .update({ fee })
        .eq('id', id)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapZiyaratRate(data)
    },
    onSuccess: (_, variables) => {
      setZiyaratValues((current) => {
        const next = { ...current }
        delete next[variables.id]
        return next
      })
      void queryClient.invalidateQueries({ queryKey: ['ziyaratRates', agencyId] })
    },
  })

  const visaRates = useMemo(() => visaQuery.data ?? [], [visaQuery.data])
  const ziyaratRates = useMemo(() => ziyaratQuery.data ?? [], [ziyaratQuery.data])

  return (
    <div className="space-y-6">
      <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
        <h2 className="text-2xl font-bold text-slate-900">Visa & Ziyarat</h2>
        <p className="mt-2 text-sm text-slate-500">Update current fees used in customer quote calculations.</p>
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        <section className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-slate-900">Visa Rates</h3>
            <p className="mt-1 text-sm text-slate-500">Maintain nationality-based visa charges.</p>
          </div>

          <div className="space-y-4">
            {visaRates.map((item) => (
              <div key={item.id} className="rounded-2xl border border-slate-200 p-4">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{item.nationality}</p>
                    <p className="mt-1 text-xs text-slate-500">Current fee: {formatSar(item.fee)}</p>
                  </div>
                  <span
                    className={[
                      'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                      item.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600',
                    ].join(' ')}
                  >
                    {item.isActive ? 'Active' : 'Inactive'}
                  </span>
                </div>

                <div className="mt-4 flex flex-col gap-3 sm:flex-row">
                  <input
                    type="number"
                    value={visaValues[item.id] ?? item.fee}
                    onChange={(event) => {
                      setVisaValues((current) => ({ ...current, [item.id]: Number(event.target.value) }))
                    }}
                    className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                  />
                  <button
                    type="button"
                    onClick={() => void visaMutation.mutateAsync({ id: item.id, fee: visaValues[item.id] ?? item.fee })}
                    disabled={visaMutation.isPending}
                    className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
                  >
                    <Save className="h-4 w-4" />
                    Save
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>

        <section className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-slate-900">Ziyarat Rates</h3>
            <p className="mt-1 text-sm text-slate-500">Adjust sightseeing package fees by package type.</p>
          </div>

          <div className="space-y-4">
            {ziyaratRates.map((item) => (
              <div key={item.id} className="rounded-2xl border border-slate-200 p-4">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{item.packageType}</p>
                    <p className="mt-1 text-xs text-slate-500">Current fee: {formatSar(item.fee)}</p>
                  </div>
                  <span
                    className={[
                      'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                      item.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600',
                    ].join(' ')}
                  >
                    {item.isActive ? 'Active' : 'Inactive'}
                  </span>
                </div>

                <div className="mt-4 flex flex-col gap-3 sm:flex-row">
                  <input
                    type="number"
                    value={ziyaratValues[item.id] ?? item.fee}
                    onChange={(event) => {
                      setZiyaratValues((current) => ({ ...current, [item.id]: Number(event.target.value) }))
                    }}
                    className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                  />
                  <button
                    type="button"
                    onClick={() =>
                      void ziyaratMutation.mutateAsync({ id: item.id, fee: ziyaratValues[item.id] ?? item.fee })
                    }
                    disabled={ziyaratMutation.isPending}
                    className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
                  >
                    <Save className="h-4 w-4" />
                    Save
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
