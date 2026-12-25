import { formatUnits } from '@/shared/lib/money'
import { BalanceSegment } from './balance-segment'
import type { Side } from './sides'

const LABEL_SHARE = 0.048

const TITLES = { debit: 'Debit', credit: 'Credit' }

interface BalanceColumnProps {
  side: Side
  scale: number
  linked: boolean
}

export function BalanceColumn({ side, scale, linked }: BalanceColumnProps) {
  const shareOf = (units: number) => units / scale
  const unlabelled = side.segments.filter(({ units }) => shareOf(units) < LABEL_SHARE)
  return (
    <section aria-label={TITLES[side.name]} className="min-w-0">
      <header className="flex flex-wrap items-baseline justify-between gap-x-3 px-1 pb-3">
        <h2 className="font-semibold">{TITLES[side.name]}</h2>
        <p className="heading text-xl sm:text-[28px]">{formatUnits(side.total)}</p>
      </header>
      <div className="h-90 sm:h-106">
        <ul
          className="overflow-hidden rounded-card transition-[height] duration-700"
          style={{ height: `${shareOf(side.total) * 100}%` }}
        >
          {side.segments.map((segment, position) => (
            <BalanceSegment
              key={segment.key}
              segment={segment}
              side={side.name}
              position={position}
              share={segment.units / side.total}
              labelled={!unlabelled.includes(segment)}
              linked={linked}
            />
          ))}
        </ul>
      </div>
      {unlabelled.map(({ key, name, units }) => (
        <p
          key={key}
          className="flex justify-between gap-3 px-3 pt-2 text-[13px] text-body sm:px-5 sm:text-[15px]"
        >
          <span className="truncate">{name}</span>
          <span>{formatUnits(units)}</span>
        </p>
      ))}
    </section>
  )
}
