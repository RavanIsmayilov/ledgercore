import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from '@/shared/lib/zod'
import { Button } from '@/shared/ui/button'
import { TextField } from '@/shared/ui/field'
import { FormError } from '@/shared/ui/form-error'
import { createWorkspace, signIn } from './api'
import { DEFAULT_CURRENCY } from './currencies'
import { WorkspaceFields } from './workspace-fields'

const schema = z.object({
  email: z.email('Enter your email address'),
  password: z.string().min(1, 'Enter your password'),
  company: z.string().trim(),
})

type Values = z.infer<typeof schema>

export function SignInForm({ onSignedIn }: { onSignedIn: () => void }) {
  const [needsWorkspace, setNeedsWorkspace] = useState(false)
  const [baseCurrency, setBaseCurrency] = useState(DEFAULT_CURRENCY)
  const { register, handleSubmit, formState, setError } = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { email: '', password: '', company: '' },
  })
  const { errors } = formState

  const submit = useMutation({
    mutationFn: async ({ company, ...credentials }: Values) => {
      if (!needsWorkspace) return signIn(credentials)
      await createWorkspace(credentials, { name: company, baseCurrency })
      return 'signed-in' as const
    },
    onSuccess: (result) => (result === 'signed-in' ? onSignedIn() : setNeedsWorkspace(true)),
  })

  const onSubmit = handleSubmit((values) => {
    if (needsWorkspace && !values.company) {
      setError('company', { message: 'Enter the name of your company' })
      return
    }
    submit.mutate(values)
  })

  return (
    <form onSubmit={onSubmit} noValidate className="grid gap-4">
      <TextField
        label="Email"
        type="email"
        autoComplete="email"
        error={errors.email?.message}
        {...register('email')}
      />
      <TextField
        label="Password"
        type="password"
        autoComplete="current-password"
        error={errors.password?.message}
        {...register('password')}
      />
      {needsWorkspace && (
        <WorkspaceFields
          currency={baseCurrency}
          onCurrencyChange={setBaseCurrency}
          nameField={
            <TextField
              label="Company"
              hint="You have no books yet, so name the first ones."
              autoFocus
              error={errors.company?.message}
              {...register('company')}
            />
          }
        />
      )}
      <FormError error={submit.error} />
      <Button type="submit" variant="primary" busy={submit.isPending} className="mt-2">
        {needsWorkspace ? 'Open the books' : 'Sign in'}
      </Button>
    </form>
  )
}
