import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'

const signupSchema = z
  .object({
    agencyName: z.string().min(2, 'Agency name is required'),
    agencyEmail: z.email('Enter a valid agency email'),
    agencyPhone: z.string().min(5, 'Agency phone is required'),
    ownerName: z.string().min(2, 'Owner name is required'),
    ownerEmail: z.email('Enter a valid owner email'),
    password: z.string().min(6, 'Password must be at least 6 characters'),
    confirmPassword: z.string().min(6, 'Please confirm your password'),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  })

type SignupFormValues = z.infer<typeof signupSchema>

export default function Signup() {
  const { user, signup } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignupFormValues>({
    resolver: zodResolver(signupSchema),
    defaultValues: {
      agencyName: '',
      agencyEmail: '',
      agencyPhone: '',
      ownerName: '',
      ownerEmail: '',
      password: '',
      confirmPassword: '',
    },
  })

  const onSubmit = handleSubmit(async (values) => {
    setError('')
    setSuccess('')

    try {
      const result = await signup({
        agencyName: values.agencyName,
        agencyEmail: values.agencyEmail,
        agencyPhone: values.agencyPhone,
        ownerName: values.ownerName,
        ownerEmail: values.ownerEmail,
        password: values.password,
      })

      if (result.requiresEmailConfirmation) {
        setSuccess('Account created. Please confirm your email, then sign in.')
        return
      }

      navigate('/', { replace: true })
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create your account')
    }
  })

  if (user) {
    return <Navigate to="/" replace />
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-primary-900 via-primary-800 to-primary-700 px-4 py-10">
      <div className="w-full max-w-3xl rounded-3xl bg-white p-8 shadow-2xl shadow-primary-950/20">
        <div className="mb-8 text-center">
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary-600">UmrahCalc Pro</p>
          <h1 className="mt-3 text-3xl font-bold text-slate-900">Create Admin Account</h1>
          <p className="mt-3 text-sm text-slate-500">Set up your agency, owner profile, and dashboard access in one step.</p>
        </div>

        <form className="space-y-8" onSubmit={onSubmit}>
          <section className="space-y-5">
            <div>
              <h2 className="text-lg font-semibold text-slate-900">Agency Details</h2>
              <p className="mt-1 text-sm text-slate-500">This creates your agency record for the admin dashboard.</p>
            </div>

            <div className="grid gap-5 md:grid-cols-2">
              <div className="md:col-span-2">
                <label className="mb-2 block text-sm font-medium text-slate-700">Agency Name</label>
                <input
                  {...register('agencyName')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.agencyName ? <p className="mt-2 text-sm text-rose-600">{errors.agencyName.message}</p> : null}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Agency Email</label>
                <input
                  type="email"
                  {...register('agencyEmail')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.agencyEmail ? <p className="mt-2 text-sm text-rose-600">{errors.agencyEmail.message}</p> : null}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Agency Phone</label>
                <input
                  {...register('agencyPhone')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.agencyPhone ? <p className="mt-2 text-sm text-rose-600">{errors.agencyPhone.message}</p> : null}
              </div>
            </div>
          </section>

          <section className="space-y-5">
            <div>
              <h2 className="text-lg font-semibold text-slate-900">Owner Account</h2>
              <p className="mt-1 text-sm text-slate-500">This creates your Supabase login and owner agent profile.</p>
            </div>

            <div className="grid gap-5 md:grid-cols-2">
              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Owner Name</label>
                <input
                  {...register('ownerName')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.ownerName ? <p className="mt-2 text-sm text-rose-600">{errors.ownerName.message}</p> : null}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Owner Email</label>
                <input
                  type="email"
                  {...register('ownerEmail')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.ownerEmail ? <p className="mt-2 text-sm text-rose-600">{errors.ownerEmail.message}</p> : null}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Password</label>
                <input
                  type="password"
                  {...register('password')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.password ? <p className="mt-2 text-sm text-rose-600">{errors.password.message}</p> : null}
              </div>

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Confirm Password</label>
                <input
                  type="password"
                  {...register('confirmPassword')}
                  className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
                />
                {errors.confirmPassword ? (
                  <p className="mt-2 text-sm text-rose-600">{errors.confirmPassword.message}</p>
                ) : null}
              </div>
            </div>
          </section>

          {error ? (
            <div className="rounded-xl border border-rose-100 bg-rose-50 px-4 py-3 text-sm text-rose-700">{error}</div>
          ) : null}

          {success ? (
            <div className="rounded-xl border border-emerald-100 bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
              {success}
            </div>
          ) : null}

          <div className="flex flex-col gap-4 border-t border-slate-100 pt-6 sm:flex-row sm:items-center sm:justify-between">
            <p className="text-sm text-slate-500">
              Already have an account?{' '}
              <Link to="/login" className="font-semibold text-primary-700 hover:text-primary-800">
                Sign in
              </Link>
            </p>
            <button
              type="submit"
              disabled={isSubmitting}
              className="rounded-xl bg-primary-700 px-5 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
            >
              {isSubmitting ? 'Creating account...' : 'Create Account'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
