import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { format, parseISO } from 'date-fns'
import { useAuth } from '../contexts/AuthContext'
import { mapAgency, supabase } from '../lib/supabase'

const agencySchema = z.object({
  name: z.string().min(2, 'Agency name is required'),
  email: z.string().email('Enter a valid email'),
  phone: z.string().min(5, 'Phone number is required'),
  primaryColor: z.string().min(4, 'Select a color'),
})

type AgencyFormValues = z.infer<typeof agencySchema>

export default function Settings() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId
  const agencyQuery = useQuery({
    queryKey: ['agency', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('agencies').select('*').eq('id', agencyId).single()

      if (error) {
        throw error
      }

      return mapAgency(data)
    },
  })
  const [logoOverride, setLogoOverride] = useState<string | null | undefined>(undefined)
  const [primaryColorOverride, setPrimaryColorOverride] = useState<string | undefined>(undefined)

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    formState: { errors },
  } = useForm<AgencyFormValues>({
    resolver: zodResolver(agencySchema),
    defaultValues: {
      name: '',
      email: '',
      phone: '',
      primaryColor: '#16a34a',
    },
  })

  const primaryColor = primaryColorOverride ?? agencyQuery.data?.primaryColor ?? '#16a34a'
  const logoPreview = logoOverride ?? agencyQuery.data?.logo ?? null

  useEffect(() => {
    if (!agencyQuery.data) return
    reset({
      name: agencyQuery.data.name,
      email: agencyQuery.data.email,
      phone: agencyQuery.data.phone,
      primaryColor: agencyQuery.data.primaryColor,
    })
  }, [agencyQuery.data, reset])

  const updateMutation = useMutation({
    mutationFn: async (values: AgencyFormValues & { logo: string | null }) => {
      const { data, error } = await supabase
        .from('agencies')
        .update({
          name: values.name,
          email: values.email,
          phone: values.phone,
          logo: values.logo,
          primary_color: values.primaryColor,
        })
        .eq('id', agencyId)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapAgency(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['agency', agencyId] })
    },
  })

  const onSubmit = handleSubmit(async (values) => {
    await updateMutation.mutateAsync({
      ...values,
      logo: logoPreview,
    })
  })

  return (
    <div className="space-y-6">
      <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
        <h2 className="text-2xl font-bold text-slate-900">Settings</h2>
        <p className="mt-2 text-sm text-slate-500">Update agency profile, branding, and subscription information.</p>
      </div>

      <div className="grid gap-6 xl:grid-cols-[2fr,1fr]">
        <form onSubmit={onSubmit} className="space-y-6 rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
          <div>
            <h3 className="text-lg font-semibold text-slate-900">Agency Profile</h3>
            <p className="mt-1 text-sm text-slate-500">Displayed across the admin dashboard and future customer outputs.</p>
          </div>

          <div className="grid gap-5 md:grid-cols-2">
            <div className="md:col-span-2">
              <label className="mb-2 block text-sm font-medium text-slate-700">Agency Name</label>
              <input
                {...register('name')}
                className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
              />
              {errors.name ? <p className="mt-2 text-sm text-rose-600">{errors.name.message}</p> : null}
            </div>

            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Email</label>
              <input
                type="email"
                {...register('email')}
                className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
              />
              {errors.email ? <p className="mt-2 text-sm text-rose-600">{errors.email.message}</p> : null}
            </div>

            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Phone</label>
              <input
                {...register('phone')}
                className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
              />
              {errors.phone ? <p className="mt-2 text-sm text-rose-600">{errors.phone.message}</p> : null}
            </div>
          </div>

          <div className="grid gap-5 md:grid-cols-2">
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Logo Upload</label>
              <input
                type="file"
                accept="image/*"
                onChange={(event) => {
                  const file = event.target.files?.[0]
                  if (!file) return
                  const reader = new FileReader()
                  reader.onload = () => {
                    if (typeof reader.result === 'string') {
                      setLogoOverride(reader.result)
                    }
                  }
                  reader.readAsDataURL(file)
                }}
                className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm text-slate-700 file:mr-4 file:rounded-lg file:border-0 file:bg-primary-50 file:px-3 file:py-2 file:text-sm file:font-medium file:text-primary-700"
              />
            </div>

            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Primary Brand Color</label>
              <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-4 py-3">
                <input
                  type="color"
                  value={primaryColor}
                  onChange={(event) => {
                    setPrimaryColorOverride(event.target.value)
                    setValue('primaryColor', event.target.value, { shouldDirty: true, shouldValidate: true })
                  }}
                  className="h-10 w-14 cursor-pointer rounded border-0 bg-transparent p-0"
                />
                <input
                  {...register('primaryColor')}
                  className="w-full bg-transparent text-sm text-slate-700 outline-none"
                />
              </div>
              {errors.primaryColor ? <p className="mt-2 text-sm text-rose-600">{errors.primaryColor.message}</p> : null}
            </div>
          </div>

          {logoPreview ? (
            <div className="rounded-2xl border border-dashed border-slate-200 p-4">
              <p className="mb-3 text-sm font-medium text-slate-700">Logo Preview</p>
              <img src={logoPreview} alt="Agency logo preview" className="h-20 rounded-xl object-contain" />
            </div>
          ) : null}

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={updateMutation.isPending}
              className="rounded-xl bg-primary-700 px-5 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
            >
              {updateMutation.isPending ? 'Saving...' : 'Save Settings'}
            </button>
          </div>
        </form>

        <div className="space-y-6">
          <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
            <h3 className="text-lg font-semibold text-slate-900">Subscription</h3>
            <div className="mt-5 space-y-4 text-sm text-slate-700">
              <div className="flex items-center justify-between">
                <span>Tier</span>
                <span className="rounded-full bg-primary-100 px-3 py-1 text-xs font-semibold text-primary-700">
                  {agencyQuery.data?.subscriptionTier ?? '-'}
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span>Expiry</span>
                <span className="font-medium text-slate-900">
                  {agencyQuery.data?.subscriptionExpiry
                    ? format(parseISO(agencyQuery.data.subscriptionExpiry), 'dd MMM yyyy')
                    : '-'}
                </span>
              </div>
            </div>
          </div>

          <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-card">
            <h3 className="text-lg font-semibold text-slate-900">Branding</h3>
            <div className="mt-5 flex items-center gap-4">
              <div
                className="h-14 w-14 rounded-2xl border border-slate-200"
                style={{ backgroundColor: agencyQuery.data?.primaryColor ?? '#16a34a' }}
              />
              <div>
                <p className="text-sm font-medium text-slate-900">Primary color</p>
                <p className="text-sm text-slate-500">{agencyQuery.data?.primaryColor ?? '#16a34a'}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
