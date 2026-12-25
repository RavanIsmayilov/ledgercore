import { Search } from 'lucide-react'
import { controlClass } from '@/shared/ui/field'
import { Select } from '@/shared/ui/select'
import type { TransactionFilter, TransactionStatus } from './types'

type StatusChoice = TransactionStatus | 'ALL'

const STATUSES: { value: StatusChoice; label: string }[] = [
  { value: 'ALL', label: 'All transactions' },
  { value: 'POSTED', label: 'Posted' },
  { value: 'REVERSED', label: 'Reversed' },
]

interface TransactionFiltersProps {
  filter: TransactionFilter
  onChange: (filter: TransactionFilter) => void
}

export const TransactionFilters = ({ filter, onChange }: TransactionFiltersProps) => (
  <div className="mb-5 flex flex-wrap gap-2">
    <div className="relative min-w-56 flex-1">
      <Search className="absolute top-3.5 left-3.5 size-4 text-body" />
      <input
        type="text"
        aria-label="Search transactions"
        placeholder="Search by description or reference"
        value={filter.text ?? ''}
        onChange={(event) => onChange({ ...filter, text: event.target.value })}
        className={`${controlClass} h-11 pl-10`}
      />
    </div>
    <Select
      label="Status"
      hideLabel
      options={STATUSES}
      value={filter.status ?? 'ALL'}
      onChange={(status) => onChange({ ...filter, status: status === 'ALL' ? undefined : status })}
      className="w-52 gap-0 max-sm:w-full"
    />
  </div>
)
