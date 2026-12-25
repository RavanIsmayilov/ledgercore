import { toUnits } from '@/shared/lib/money'
import type { Direction, Entry } from './types'

export const onSide = (entries: Entry[], direction: Direction) =>
  entries.filter((entry) => entry.direction === direction)

export const totalUnits = (entries: Entry[]) =>
  onSide(entries, 'DEBIT').reduce((total, { amount }) => total + toUnits(amount), 0)

export function describeFlow(entries: Entry[], nameOf: (accountId: string) => string) {
  const names = (direction: Direction) =>
    onSide(entries, direction)
      .map(({ accountId }) => nameOf(accountId))
      .join(', ')
  return `${names('CREDIT')} to ${names('DEBIT')}`
}
