import { useState } from 'react'
import { useHasRole } from '@/shared/api/session'
import { formatDateTime } from '@/shared/lib/time'
import { Button } from '@/shared/ui/button'
import { Dialog, DialogActions } from '@/shared/ui/dialog'
import { EntryTable } from './entry-table'
import { ReverseForm } from './reverse-form'
import type { Transaction } from './types'

interface TransactionDialogProps {
  transaction: Transaction
  nameOf: (accountId: string) => string
  onClose: () => void
}

const TransactionFacts = ({ transaction }: { transaction: Transaction }) => (
  <span className="flex flex-wrap gap-x-4">
    <time dateTime={transaction.effectiveAt}>{formatDateTime(transaction.effectiveAt)}</time>
    <span>{transaction.reference}</span>
    {transaction.externalReference && <span>Refers to {transaction.externalReference}</span>}
  </span>
)

export function TransactionDialog({ transaction, nameOf, onClose }: TransactionDialogProps) {
  const [reversing, setReversing] = useState(false)
  const canPost = useHasRole('OWNER', 'ADMIN', 'OPERATOR')
  const { description, reference, status, entries } = transaction
  return (
    <Dialog
      open
      onOpenChange={(open) => !open && onClose()}
      title={description ?? reference}
      description={<TransactionFacts transaction={transaction} />}
      className="max-w-xl"
    >
      <div className="grid gap-6">
        <EntryTable entries={entries} nameOf={nameOf} />
        {status === 'REVERSED' && (
          <p className="text-body">
            This transaction is reversed, so it no longer changes any balance.
          </p>
        )}
        {reversing && (
          <ReverseForm
            transaction={transaction}
            onCancel={() => setReversing(false)}
            onDone={onClose}
          />
        )}
        {status === 'POSTED' && canPost && !reversing && (
          <DialogActions>
            <Button variant="outline" onClick={() => setReversing(true)}>
              Reverse it
            </Button>
          </DialogActions>
        )}
      </div>
    </Dialog>
  )
}
