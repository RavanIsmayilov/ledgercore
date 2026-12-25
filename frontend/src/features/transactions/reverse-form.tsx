import { type FormEvent, useState } from 'react'
import { Button } from '@/shared/ui/button'
import { DialogActions } from '@/shared/ui/dialog'
import { TextField } from '@/shared/ui/field'
import { FormError } from '@/shared/ui/form-error'
import { useNotify } from '@/shared/ui/toaster'
import { useReverseTransaction } from './api'
import type { Transaction } from './types'

interface ReverseFormProps {
  transaction: Transaction
  onCancel: () => void
  onDone: () => void
}

export function ReverseForm({ transaction, onCancel, onDone }: ReverseFormProps) {
  const [reason, setReason] = useState('')
  const notify = useNotify()
  const reverse = useReverseTransaction(transaction.id)

  const submit = (event: FormEvent) => {
    event.preventDefault()
    reverse.mutate(reason.trim(), {
      onSuccess: () => {
        notify.success(`${transaction.description ?? transaction.reference} is reversed`)
        onDone()
      },
    })
  }

  return (
    <form onSubmit={submit} className="grid gap-5">
      <TextField
        label="Why do you reverse it?"
        hint="The entries stay. A second transaction with the sides swapped cancels them."
        autoFocus
        maxLength={200}
        value={reason}
        onChange={(event) => setReason(event.target.value)}
      />
      <FormError error={reverse.error} />
      <DialogActions>
        <Button variant="quiet" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" variant="danger" disabled={!reason.trim()} busy={reverse.isPending}>
          Reverse
        </Button>
      </DialogActions>
    </form>
  )
}
