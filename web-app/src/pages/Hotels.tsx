import { useEffect, useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Pencil, Plus, Trash2, X } from 'lucide-react'
import type { Hotel } from '../types'
import { useAuth } from '../contexts/AuthContext'
import { mapHotel, supabase } from '../lib/supabase'

const hotelSchema = z.object({
  name: z.string().min(2, 'Hotel name is required'),
  city: z.enum(['Makkah', 'Madinah']),
  baseRatePerNight: z.number().min(1, 'Base rate must be greater than zero'),
})

type HotelFormValues = z.infer<typeof hotelSchema>

const initialValues: HotelFormValues = {
  name: '',
  city: 'Makkah',
  baseRatePerNight: 0,
}

function formatSar(value: number) {
  return new Intl.NumberFormat('en-SA', {
    style: 'currency',
    currency: 'SAR',
    maximumFractionDigits: 0,
  }).format(value)
}

function HotelModal({
  hotel,
  onClose,
  onSave,
  isPending,
}: {
  hotel: Hotel | null
  onClose: () => void
  onSave: (values: HotelFormValues) => void | Promise<void>
  isPending: boolean
}) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<HotelFormValues>({
    resolver: zodResolver(hotelSchema),
    defaultValues: initialValues,
  })

  useEffect(() => {
    reset(
      hotel
        ? {
            name: hotel.name,
            city: hotel.city,
            baseRatePerNight: hotel.baseRatePerNight,
          }
        : initialValues
    )
  }, [hotel, reset])

  const title = hotel ? 'Edit Hotel' : 'Add Hotel'

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 px-4">
      <div className="w-full max-w-lg rounded-3xl bg-white p-6 shadow-2xl">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h3 className="text-xl font-semibold text-slate-900">{title}</h3>
            <p className="mt-1 text-sm text-slate-500">Manage hotel base pricing for agency quotes.</p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 text-slate-500 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form className="space-y-5" onSubmit={handleSubmit((values) => void onSave(values))}>
          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Name</label>
            <input
              {...register('name')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.name ? <p className="mt-2 text-sm text-rose-600">{errors.name.message}</p> : null}
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">City</label>
            <select
              {...register('city')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            >
              <option value="Makkah">Makkah</option>
              <option value="Madinah">Madinah</option>
            </select>
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Base Rate Per Night (SAR)</label>
            <input
              type="number"
              {...register('baseRatePerNight', { valueAsNumber: true })}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.baseRatePerNight ? (
              <p className="mt-2 text-sm text-rose-600">{errors.baseRatePerNight.message}</p>
            ) : null}
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl border border-slate-200 px-4 py-3 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isPending}
              className="rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
            >
              {isPending ? 'Saving...' : 'Save Hotel'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Hotels() {
  const { user } = useAuth()
  const [isOpen, setIsOpen] = useState(false)
  const [editingHotel, setEditingHotel] = useState<Hotel | null>(null)
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId

  const hotelsQuery = useQuery({
    queryKey: ['hotels', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('hotels').select('*').eq('agency_id', agencyId)

      if (error) {
        throw error
      }

      return (data ?? []).map(mapHotel)
    },
  })

  useEffect(() => {
    if (!agencyId) {
      return
    }

    const channel = supabase
      .channel(`hotels-${agencyId}`)
      .on(
        'postgres_changes',
        {
          event: '*',
          schema: 'public',
          table: 'hotels',
          filter: `agency_id=eq.${agencyId}`,
        },
        () => {
          void queryClient.invalidateQueries({ queryKey: ['hotels', agencyId] })
        }
      )
      .subscribe()

    return () => {
      void supabase.removeChannel(channel)
    }
  }, [agencyId, queryClient])

  const addMutation = useMutation({
    mutationFn: async (values: HotelFormValues) => {
      const { data, error } = await supabase
        .from('hotels')
        .insert({
          agency_id: agencyId,
          name: values.name,
          city: values.city,
          base_rate_per_night: values.baseRatePerNight,
          is_active: true,
        })
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapHotel(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['hotels', agencyId] })
      setIsOpen(false)
      setEditingHotel(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: async ({ id, values }: { id: string; values: HotelFormValues }) => {
      const { data, error } = await supabase
        .from('hotels')
        .update({
          name: values.name,
          city: values.city,
          base_rate_per_night: values.baseRatePerNight,
          updated_at: new Date().toISOString(),
        })
        .eq('id', id)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapHotel(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['hotels', agencyId] })
      setIsOpen(false)
      setEditingHotel(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      const { error } = await supabase.from('hotels').delete().eq('id', id)

      if (error) {
        throw error
      }
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['hotels', agencyId] })
    },
  })

  const sortedHotels = useMemo(
    () => [...(hotelsQuery.data ?? [])].sort((a, b) => a.city.localeCompare(b.city) || a.name.localeCompare(b.name)),
    [hotelsQuery.data]
  )

  const handleSave = async (values: HotelFormValues) => {
    if (editingHotel) {
      await updateMutation.mutateAsync({ id: editingHotel.id, values })
      return
    }
    await addMutation.mutateAsync(values)
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 rounded-3xl border border-slate-200 bg-white p-6 shadow-card sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Hotels</h2>
          <p className="mt-1 text-sm text-slate-500">Maintain base room rates for Makkah and Madinah packages.</p>
        </div>
        <button
          type="button"
          onClick={() => {
            setEditingHotel(null)
            setIsOpen(true)
          }}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800"
        >
          <Plus className="h-4 w-4" />
          Add Hotel
        </button>
      </div>

      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-card">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Name</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">City</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Base Rate</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Status</th>
                <th className="px-6 py-4 text-right text-xs font-semibold uppercase tracking-wider text-slate-500">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {sortedHotels.map((hotel) => (
                <tr key={hotel.id} className="hover:bg-slate-50">
                  <td className="px-6 py-4 text-sm font-medium text-slate-900">{hotel.name}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{hotel.city}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{formatSar(hotel.baseRatePerNight)}</td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                        hotel.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600',
                      ].join(' ')}
                    >
                      {hotel.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex justify-end gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingHotel(hotel)
                          setIsOpen(true)
                        }}
                        className="rounded-xl border border-slate-200 p-2 text-slate-600 transition hover:bg-slate-50"
                      >
                        <Pencil className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          if (window.confirm(`Delete ${hotel.name}?`)) {
                            void deleteMutation.mutateAsync(hotel.id)
                          }
                        }}
                        className="rounded-xl border border-rose-200 p-2 text-rose-600 transition hover:bg-rose-50"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {!sortedHotels.length ? (
                <tr>
                  <td colSpan={5} className="px-6 py-10 text-center text-sm text-slate-500">
                    No hotels found.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>

      {isOpen ? (
        <HotelModal
          hotel={editingHotel}
          onClose={() => {
            setIsOpen(false)
            setEditingHotel(null)
          }}
          onSave={handleSave}
          isPending={addMutation.isPending || updateMutation.isPending}
        />
      ) : null}
    </div>
  )
}
