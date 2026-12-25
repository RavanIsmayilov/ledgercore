import { useState } from 'react'
import { useHasRole } from '@/shared/api/session'
import { Button } from '@/shared/ui/button'
import { Dialog } from '@/shared/ui/dialog'
import { TransactionForm } from './transaction-form'

export function PostTransaction() {
  const [open, setOpen] = useState(false)
  const canPost = useHasRole('OWNER', 'ADMIN', 'OPERATOR')
  if (!canPost) return null
  return (
    <>
      <Button variant="primary" onClick={() => setOpen(true)}>
        Post a transaction
      </Button>
      <Dialog
        open={open}
        onOpenChange={setOpen}
        title="Post a transaction"
        description="Debit the accounts that receive and credit the accounts that give."
        className="max-w-2xl"
      >
        <TransactionForm onDone={() => setOpen(false)} />
      </Dialog>
    </>
  )
}
