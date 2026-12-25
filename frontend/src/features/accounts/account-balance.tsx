import { netUnits } from '@/features/balance/sides'
import { formatUnits } from '@/shared/lib/money'
import type { Account } from './types'

export function AccountBalance({ account }: { account: Account }) {
  const units = netUnits(account)
  const side = units < 0 ? 'credit' : 'debit'
  return (
    <span className="whitespace-nowrap">
      <span className="font-semibold">{formatUnits(Math.abs(units))}</span>
      {units !== 0 && <span className="ml-1.5 text-body">{side}</span>}
    </span>
  )
}
