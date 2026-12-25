import { formatUnits } from '@/shared/lib/money'
import { type Draft, totalsOf } from './draft'

function advise(debit: number, difference: number) {
  if (difference === 0) return debit === 0 ? 'Both sides must be equal' : 'Both sides are equal'
  const side = difference > 0 ? 'credit' : 'debit'
  return `${formatUnits(Math.abs(difference))} is missing on the ${side} side`
}

export function DraftTotals({ draft }: { draft: Draft }) {
  const { debit, credit, difference } = totalsOf(draft)
  const largest = Math.max(debit, credit, 1)
  return (
    <div className="grid gap-3 rounded-2xl bg-wash p-4">
      <p role="status" className="font-semibold">
        {advise(debit, difference)}
      </p>
      <div className="grid grid-cols-2 gap-1.5">
        {[
          { side: 'Debit', units: debit, fill: 'bg-lime ml-auto' },
          { side: 'Credit', units: credit, fill: 'bg-forest' },
        ].map(({ side, units, fill }) => (
          <div key={side} className="grid gap-1.5">
            <div
              className={`h-3 rounded-full transition-[width] duration-300 ${fill}`}
              style={{ width: `${(units / largest) * 100}%` }}
            />
            <p className={side === 'Debit' ? 'text-right' : undefined}>
              <span className="text-body">{side}</span> {formatUnits(units)}
            </p>
          </div>
        ))}
      </div>
    </div>
  )
}
