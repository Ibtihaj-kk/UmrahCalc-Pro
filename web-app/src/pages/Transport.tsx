import { useEffect, useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Pencil, Plus, Trash2, X } from 'lucide-react'
import type { TransportOption } from '../types'
import { useAuth } from '../contexts/AuthContext'
import { mapTransportOption, supabase } from '../lib/supabase'

const transportSchema = z.object({
  type: z.enum(['PRIVATE', 'SHARED']),
  route: z.string().min(3, 'Route is required'),
  cost: z.number().min(1, 'Cost must be greater than zero'),
})

type TransportFormValues = z.infer<typeof transportSchema>

const initialValues: TransportFormValues = {
  type: 'PRIVATE',
  route: '',
  cost: 0,
}

function formatSar(value: number) {
  return new Intl.NumberFormat('en-SA', {
    style: 'currency',
    currency: 'SAR',
    maximumFractionDigits: 0,
  }).format(value)
}

function TransportModal({
  option,
  onClose,
  onSave,
  isPending,
}: {
  option: TransportOption | null
  onClose: () => void
  onSave: (values: TransportFormValues) => void | Promise<void>
  isPending: boolean
}) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<TransportFormValues>({
    resolver: zodResolver(transportSchema),
    defaultValues: initialValues,
  })

  useEffect(() => {
    reset(
      option
        ? {
            type: option.type,
            route: option.route,
            cost: option.cost,
          }
        : initialValues
    )
  }, [option, reset])

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 px-4">
      <div className="w-full max-w-lg rounded-3xl bg-white p-6 shadow-2xl">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h3 className="text-xl font-semibold text-slate-900">{option ? 'Edit Transport' : 'Add Transport'}</h3>
            <p className="mt-1 text-sm text-slate-500">Configure transfer options used in Umrah packages.</p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 text-slate-500 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form className="space-y-5" onSubmit={handleSubmit((values) => void onSave(values))}>
          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Type</label>
            <select
              {...register('type')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            >
              <option value="PRIVATE">Private</option>
              <option value="SHARED">Shared</option>
            </select>
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Route</label>
            <input
              {...register('route')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.route ? <p className="mt-2 text-sm text-rose-600">{errors.route.message}</p> : null}
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Cost (SAR)</label>
            <input
              type="number"
              {...register('cost', { valueAsNumber: true })}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.cost ? <p className="mt-2 text-sm text-rose-600">{errors.cost.message}</p> : null}
          </div>

          <div className="flex justify-end gap-3">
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
              {isPending ? 'Saving...' : 'Save Transport'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Transport() {
  const { user } = useAuth()
  const [isOpen, setIsOpen] = useState(false)
  const [editingOption, setEditingOption] = useState<TransportOption | null>(null)
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId

  const transportQuery = useQuery({
    queryKey: ['transport', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('transport_options').select('*').eq('agency_id', agencyId)

      if (error) {
        throw error
      }

      return (data ?? []).map(mapTransportOption)
    },
  })

  useEffect(() => {
    if (!agencyId) {
      return
    }

    const channel = supabase
      .channel(`transport-options-${agencyId}`)
      .on(
        'postgres_changes',
        {
          event: '*',
          schema: 'public',
          table: 'transport_options',
          filter: `agency_id=eq.${agencyId}`,
        },
        () => {
          void queryClient.invalidateQueries({ queryKey: ['transport', agencyId] })
        }
      )
      .subscribe()

    return () => {
      void supabase.removeChannel(channel)
    }
  }, [agencyId, queryClient])

  const addMutation = useMutation({
    mutationFn: async (values: TransportFormValues) => {
      const { data, error } = await supabase
        .from('transport_options')
        .insert({
          agency_id: agencyId,
          type: values.type,
          route: values.route,
          cost: values.cost,
          is_active: true,
        })
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapTransportOption(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['transport', agencyId] })
      setIsOpen(false)
      setEditingOption(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: async ({ id, values }: { id: string; values: TransportFormValues }) => {
      const { data, error } = await supabase
        .from('transport_options')
        .update({
          type: values.type,
          route: values.route,
          cost: values.cost,
        })
        .eq('id', id)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapTransportOption(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['transport', agencyId] })
      setIsOpen(false)
      setEditingOption(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      const { error } = await supabase.from('transport_options').delete().eq('id', id)

      if (error) {
        throw error
      }
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['transport', agencyId] })
    },
  })

  const transportOptions = useMemo(
    () => [...(transportQuery.data ?? [])].sort((a, b) => a.route.localeCompare(b.route)),
    [transportQuery.data]
  )

  const handleSave = async (values: TransportFormValues) => {
    if (editingOption) {
      await updateMutation.mutateAsync({ id: editingOption.id, values })
      return
    }
    await addMutation.mutateAsync(values)
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 rounded-3xl border border-slate-200 bg-white p-6 shadow-card sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Transport</h2>
          <p className="mt-1 text-sm text-slate-500">Manage private and shared transfer options for key routes.</p>
        </div>
        <button
          type="button"
          onClick={() => {
            setEditingOption(null)
            setIsOpen(true)
          }}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800"
        >
          <Plus className="h-4 w-4" />
          Add Transport
        </button>
      </div>

      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-card">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Type</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Route</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Cost</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Status</th>
                <th className="px-6 py-4 text-right text-xs font-semibold uppercase tracking-wider text-slate-500">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {transportOptions.map((option) => (
                <tr key={option.id} className="hover:bg-slate-50">
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                        option.type === 'PRIVATE' ? 'bg-amber-100 text-amber-700' : 'bg-sky-100 text-sky-700',
                      ].join(' ')}
                    >
                      {option.type === 'PRIVATE' ? 'Private' : 'Shared'}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-sm text-slate-700">{option.route}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{formatSar(option.cost)}</td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                        option.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600',
                      ].join(' ')}
                    >
                      {option.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex justify-end gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingOption(option)
                          setIsOpen(true)
                        }}
                        className="rounded-xl border border-slate-200 p-2 text-slate-600 transition hover:bg-slate-50"
                      >
                        <Pencil className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          if (window.confirm(`Delete ${option.route}?`)) {
                            void deleteMutation.mutateAsync(option.id)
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
              {!transportOptions.length ? (
                <tr>
                  <td colSpan={5} className="px-6 py-10 text-center text-sm text-slate-500">
                    No transport options found.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>

      {isOpen ? (
        <TransportModal
          option={editingOption}
          onClose={() => {
            setIsOpen(false)
            setEditingOption(null)
          }}
          onSave={handleSave}
          isPending={addMutation.isPending || updateMutation.isPending}
        />
      ) : null}
    </div>
  )
}
