import { useState } from 'react'
import { useHasRole } from '@/shared/api/session'
import { Button } from '@/shared/ui/button'
import { ConfirmDialog } from '@/shared/ui/confirm-dialog'
import { useNotify } from '@/shared/ui/toaster'
import { type AccountAction, useChangeAccount } from './api'
import type { Account, AccountStatus } from './types'

interface Choice {
  action: AccountAction
  label: string
  effect: string
  done: string
}

const FREEZE: Choice = {
  action: 'freeze',
  label: 'Freeze',
  effect: 'No one can post to this account until you unfreeze it. Its balance stays.',
  done: 'is frozen',
}

const UNFREEZE: Choice = {
  action: 'unfreeze',
  label: 'Unfreeze',
  effect: 'The account accepts transactions again.',
  done: 'accepts transactions again',
}

const CLOSE: Choice = {
  action: 'close',
  label: 'Close',
  effect: 'A closed account never accepts a transaction again. Its balance must be zero.',
  done: 'is closed',
}

const CHOICES: Record<AccountStatus, Choice[]> = {
  ACTIVE: [FREEZE, CLOSE],
  FROZEN: [UNFREEZE, CLOSE],
  CLOSED: [],
}

export function AccountActions({ account }: { account: Account }) {
  const [choice, setChoice] = useState<Choice | null>(null)
  const canManage = useHasRole('OWNER', 'ADMIN')
  const notify = useNotify()
  const change = useChangeAccount(account.id)

  const cancel = () => {
    setChoice(null)
    change.reset()
  }
  const confirm = ({ action, done }: Choice) =>
    change.mutate(action, {
      onSuccess: () => {
        notify.success(`${account.name} ${done}`)
        setChoice(null)
      },
    })

  if (!canManage) return null
  return (
    <>
      {CHOICES[account.status].map((option) => (
        <Button key={option.action} onClick={() => setChoice(option)}>
          {option.label}
        </Button>
      ))}
      {choice && (
        <ConfirmDialog
          open
          title={`${choice.label} ${account.name}?`}
          confirmLabel={choice.label}
          busy={change.isPending}
          error={change.error}
          onClose={cancel}
          onConfirm={() => confirm(choice)}
        >
          {choice.effect}
        </ConfirmDialog>
      )}
    </>
  )
}
