import type { Account } from '@/features/accounts/types'
import { toUnits } from '@/shared/lib/money'

type Balances = Pick<Account, 'currentDebit' | 'currentCredit'>

export type BalancedAccount = Pick<Account, 'id' | 'name' | 'currency'> & Balances

export type SideName = 'debit' | 'credit'

export interface Segment {
  key: string
  name: string
  units: number
  accountId?: string
}

export interface Side {
  name: SideName
  total: number
  segments: Segment[]
}

const MAX_SEGMENTS = 5

export const netUnits = ({ currentDebit, currentCredit }: Balances) =>
  toUnits(currentDebit) - toUnits(currentCredit)

const sum = (segments: Segment[]) => segments.reduce((total, { units }) => total + units, 0)

function gatherSmall(segments: Segment[]) {
  if (segments.length <= MAX_SEGMENTS) return segments
  const shown = segments.slice(0, MAX_SEGMENTS - 1)
  const rest = segments.slice(shown.length)
  return [...shown, { key: 'rest', name: `${rest.length} more accounts`, units: sum(rest) }]
}

function sideOf(name: SideName, accounts: BalancedAccount[]): Side {
  const direction = name === 'debit' ? 1 : -1
  const segments = accounts
    .map((account) => ({
      key: account.id,
      accountId: account.id,
      name: account.name,
      units: netUnits(account) * direction,
    }))
    .filter(({ units }) => units > 0)
    .sort((one, other) => other.units - one.units)
  return { name, total: sum(segments), segments: gatherSmall(segments) }
}

export function balanceOf(accounts: BalancedAccount[], currency: string) {
  const counted = accounts.filter((account) => account.currency === currency)
  const debit = sideOf('debit', counted)
  const credit = sideOf('credit', counted)
  return {
    debit,
    credit,
    accountCount: counted.length,
    difference: Math.abs(debit.total - credit.total),
    isEmpty: debit.total === 0 && credit.total === 0,
  }
}

export type Balance = ReturnType<typeof balanceOf>
