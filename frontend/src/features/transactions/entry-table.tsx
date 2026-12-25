import { formatUnits, toUnits } from '@/shared/lib/money'
import { onSide, totalUnits } from './entries'
import type { Direction, Entry } from './types'

interface EntryTableProps {
  entries: Entry[]
  nameOf: (accountId: string) => string
}

const amountOn = (side: Direction, { direction, amount }: Entry) =>
  direction === side && formatUnits(toUnits(amount))

export function EntryTable({ entries, nameOf }: EntryTableProps) {
  const total = formatUnits(totalUnits(entries))
  const ordered = [...onSide(entries, 'DEBIT'), ...onSide(entries, 'CREDIT')]
  return (
    <table className="w-full [&_td]:py-3 [&_td:not(:first-child)]:pl-4 [&_td:not(:first-child)]:text-right">
      <thead className="text-[15px] text-muted">
        <tr>
          <th className="pb-2 text-left font-normal">Account</th>
          <th className="pb-2 text-right font-normal">Debit</th>
          <th className="pb-2 text-right font-normal">Credit</th>
        </tr>
      </thead>
      <tbody>
        {ordered.map((entry) => (
          <tr key={entry.id} className="border-t border-rule">
            <td>{nameOf(entry.accountId)}</td>
            <td>{amountOn('DEBIT', entry)}</td>
            <td>{amountOn('CREDIT', entry)}</td>
          </tr>
        ))}
      </tbody>
      <tfoot className="border-t-2 border-ink font-semibold">
        <tr>
          <td>Total</td>
          <td>{total}</td>
          <td>{total}</td>
        </tr>
      </tfoot>
    </table>
  )
}
