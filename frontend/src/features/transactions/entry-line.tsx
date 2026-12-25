import { X } from 'lucide-react'
import type { Account } from '@/features/accounts/types'
import type { SideName } from '@/features/balance/sides'
import { cn } from '@/shared/lib/cn'
import { parseUnits } from '@/shared/lib/money'
import { controlClass } from '@/shared/ui/field'
import { IconButton } from '@/shared/ui/icon-button'
import { Select } from '@/shared/ui/select'
import { type DraftLine, withAmount } from './draft'

const GRID = 'grid items-center gap-2'
const FIXED_GRID = 'grid-cols-2 sm:grid-cols-[minmax(0,1.6fr)_1fr_1fr]'
const REMOVABLE_GRID = 'grid-cols-[1fr_1fr_2.25rem] sm:grid-cols-[minmax(0,1.6fr)_1fr_1fr_2.25rem]'

interface EntryLineProps {
  line: DraftLine
  position: number
  accounts: Account[]
  onChange: (line: DraftLine) => void
  onRemove?: () => void
}

export function EntryLine({ line, position, accounts, onChange, onRemove }: EntryLineProps) {
  const amountInput = (side: SideName, label: string) => (
    <input
      inputMode="decimal"
      autoComplete="off"
      placeholder={label}
      aria-label={`${label}, line ${position}`}
      aria-invalid={line[side] !== '' && parseUnits(line[side]) === null}
      value={line[side]}
      onChange={(event) => onChange(withAmount(line, side, event.target.value))}
      className={`${controlClass} h-11 text-right`}
    />
  )
  return (
    <li className={cn(GRID, onRemove ? REMOVABLE_GRID : FIXED_GRID)}>
      <Select
        label={`Account, line ${position}`}
        hideLabel
        placeholder="Choose an account"
        options={accounts.map(({ id, name }) => ({ value: id, label: name }))}
        value={line.accountId}
        onChange={(accountId) => onChange({ ...line, accountId })}
        className="min-w-0 gap-0 max-sm:col-span-full"
      />
      {amountInput('debit', 'Debit')}
      {amountInput('credit', 'Credit')}
      {onRemove && <IconButton icon={X} label={`Remove line ${position}`} onClick={onRemove} />}
    </li>
  )
}
