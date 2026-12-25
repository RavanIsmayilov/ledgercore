import { Plus } from 'lucide-react'
import { type FormEvent, useState } from 'react'
import { useAccounts } from '@/features/accounts/api'
import { useWorkspace } from '@/shared/api/session'
import { Button } from '@/shared/ui/button'
import { DialogActions } from '@/shared/ui/dialog'
import { TextField } from '@/shared/ui/field'
import { FormError } from '@/shared/ui/form-error'
import { useNotify } from '@/shared/ui/toaster'
import { usePostTransaction } from './api'
import {
  canRemoveLine,
  type Draft,
  type DraftLine,
  emptyDraft,
  emptyLine,
  toTransaction,
} from './draft'
import { DraftTotals } from './draft-totals'
import { EntryLine } from './entry-line'

function useDraft() {
  const [draft, setDraft] = useState<Draft>(emptyDraft)
  const setLines = (change: (lines: DraftLine[]) => DraftLine[]) =>
    setDraft((current) => ({ ...current, lines: change(current.lines) }))
  return {
    draft,
    describe: (description: string) => setDraft((current) => ({ ...current, description })),
    addLine: () => setLines((lines) => [...lines, emptyLine()]),
    changeLine: (next: DraftLine) =>
      setLines((lines) => lines.map((line) => (line.id === next.id ? next : line))),
    removeLine: (id: string) => setLines((lines) => lines.filter((line) => line.id !== id)),
  }
}

export function TransactionForm({ onDone }: { onDone: () => void }) {
  const { draft, describe, addLine, changeLine, removeLine } = useDraft()
  const { baseCurrency } = useWorkspace()
  const { data: accounts = [] } = useAccounts()
  const notify = useNotify()
  const post = usePostTransaction()
  const transaction = toTransaction(draft, baseCurrency)
  const usable = accounts.filter(
    ({ status, currency }) => status === 'ACTIVE' && currency === baseCurrency,
  )

  const submit = (event: FormEvent) => {
    event.preventDefault()
    if (!transaction) return
    post.mutate(transaction, {
      onSuccess: ({ description }) => {
        notify.success(`${description} is posted`)
        onDone()
      },
    })
  }

  return (
    <form onSubmit={submit} className="grid gap-5">
      <TextField
        label="What happened"
        autoComplete="off"
        maxLength={240}
        value={draft.description}
        onChange={(event) => describe(event.target.value)}
      />
      <div className="grid justify-items-start gap-3">
        <ul className="grid w-full gap-4 sm:gap-2">
          {draft.lines.map((line, index) => (
            <EntryLine
              key={line.id}
              line={line}
              position={index + 1}
              accounts={usable}
              onChange={changeLine}
              onRemove={canRemoveLine(draft) ? () => removeLine(line.id) : undefined}
            />
          ))}
        </ul>
        <Button variant="quiet" size="small" onClick={addLine} className="-ml-2">
          <Plus className="size-4" />
          Add a line
        </Button>
      </div>
      <DraftTotals draft={draft} />
      <FormError error={post.error} />
      <DialogActions>
        <Button variant="quiet" onClick={onDone}>
          Cancel
        </Button>
        <Button type="submit" variant="primary" disabled={!transaction} busy={post.isPending}>
          Post
        </Button>
      </DialogActions>
    </form>
  )
}
