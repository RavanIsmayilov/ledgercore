import { formatUnits } from '@/shared/lib/money'
import { formatWhen } from '@/shared/lib/time'
import { Badge } from '@/shared/ui/badge'
import { describeFlow, totalUnits } from './entries'
import type { Transaction } from './types'

interface TransactionRowProps {
  transaction: Transaction
  nameOf: (accountId: string) => string
  onOpen: () => void
}

export function TransactionRow({ transaction, nameOf, onOpen }: TransactionRowProps) {
  const { description, reference, status, effectiveAt, entries } = transaction
  return (
    <li className="border-t border-rule">
      <button
        type="button"
        onClick={onOpen}
        className="grid w-full grid-cols-[1fr_auto] items-baseline gap-x-6 gap-y-0.5 rounded-lg py-3.5 text-left transition-colors hover:bg-wash md:grid-cols-[4rem_minmax(0,1fr)_minmax(0,1fr)_7rem]"
      >
        <time dateTime={effectiveAt} className="text-muted max-md:order-3">
          {formatWhen(effectiveAt)}
        </time>
        <span className="flex min-w-0 items-baseline gap-2.5">
          <span className="truncate font-semibold">{description ?? reference}</span>
          {status === 'REVERSED' && <Badge tone="plain">Reversed</Badge>}
        </span>
        <span className="truncate text-body max-md:order-4 max-md:hidden">
          {describeFlow(entries, nameOf)}
        </span>
        <span className="text-right font-semibold">{formatUnits(totalUnits(entries))}</span>
      </button>
    </li>
  )
}
