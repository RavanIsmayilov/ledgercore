import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { useWorkspace } from '@/shared/api/session'
import { z } from '@/shared/lib/zod'
import { Button } from '@/shared/ui/button'
import { Dialog, DialogActions } from '@/shared/ui/dialog'
import { TextField } from '@/shared/ui/field'
import { FormError } from '@/shared/ui/form-error'
import { Select } from '@/shared/ui/select'
import { useNotify } from '@/shared/ui/toaster'
import { useCreateAccount } from './api'
import { ACCOUNT_TYPES, TYPE_HINTS, TYPE_LABELS } from './types'

const schema = z.object({
  name: z.string().trim().min(1, 'Enter a name for the account').max(120, 'Use a shorter name'),
  type: z.enum(ACCOUNT_TYPES),
})

type Values = z.infer<typeof schema>

const TYPE_OPTIONS = ACCOUNT_TYPES.map((value) => ({ value, label: TYPE_LABELS[value] }))

function NewAccountForm({ onDone }: { onDone: () => void }) {
  const { baseCurrency } = useWorkspace()
  const notify = useNotify()
  const create = useCreateAccount()
  const { register, control, handleSubmit, formState } = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { name: '', type: 'ASSET' },
  })
  const type = useWatch({ control, name: 'type' })

  const submit = handleSubmit((values) =>
    create.mutate(
      { ...values, currency: baseCurrency },
      {
        onSuccess: ({ name }) => {
          notify.success(`${name} is open`)
          onDone()
        },
      },
    ),
  )

  return (
    <form onSubmit={submit} noValidate className="grid gap-5">
      <TextField
        label="Name"
        autoComplete="off"
        error={formState.errors.name?.message}
        {...register('name')}
      />
      <div className="grid gap-1.5">
        <Controller
          control={control}
          name="type"
          render={({ field }) => (
            <Select
              label="Type"
              options={TYPE_OPTIONS}
              value={field.value}
              onChange={field.onChange}
            />
          )}
        />
        <p className="text-sm text-body">{TYPE_HINTS[type]}</p>
      </div>
      <FormError error={create.error} />
      <DialogActions>
        <Button variant="quiet" onClick={onDone}>
          Cancel
        </Button>
        <Button type="submit" variant="primary" busy={create.isPending}>
          Open account
        </Button>
      </DialogActions>
    </form>
  )
}

export function NewAccount() {
  const [open, setOpen] = useState(false)
  return (
    <>
      <Button variant="primary" onClick={() => setOpen(true)}>
        Open an account
      </Button>
      <Dialog open={open} onOpenChange={setOpen} title="Open an account">
        <NewAccountForm onDone={() => setOpen(false)} />
      </Dialog>
    </>
  )
}
