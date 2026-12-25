import { Link } from '@tanstack/react-router'
import { motion } from 'motion/react'
import { formatUnits } from '@/shared/lib/money'
import type { Segment, SideName } from './sides'

const SHADES: Record<SideName, string[]> = {
  debit: ['#9fe870', '#b4ed8e', '#c5edab', '#d5f3c1', '#eafbe0'],
  credit: ['#163300', '#2c4f12', '#43662a', '#547638', '#5f8143'],
}

const INKS: Record<SideName, string> = { debit: '#0e0f0c', credit: '#ffffff' }

const ROOMY_SHARE = 0.1

interface BalanceSegmentProps {
  segment: Segment
  side: SideName
  position: number
  share: number
  labelled: boolean
  linked: boolean
}

export function BalanceSegment(props: BalanceSegmentProps) {
  const { segment, side, position, share, labelled, linked } = props
  const { name, units, accountId } = segment
  const amount = formatUnits(units)
  return (
    <motion.li
      initial={false}
      animate={{ height: `${share * 100}%` }}
      transition={{ type: 'spring', duration: 0.7, bounce: 0.15 }}
      style={{ background: SHADES[side][position], color: INKS[side] }}
      className="relative flex justify-between gap-3 overflow-hidden px-3 text-[13px] sm:px-5 sm:text-[15px]"
    >
      {labelled && (
        <span
          className={`flex w-full min-w-0 justify-between gap-3 ${share > ROOMY_SHARE ? 'pt-3' : 'items-center'}`}
        >
          <span className="truncate">{name}</span>
          <span className="font-semibold">{amount}</span>
        </span>
      )}
      {linked && accountId && (
        <Link
          to="/accounts/$accountId"
          params={{ accountId }}
          title={`${name} ${amount}`}
          aria-label={`${name} ${amount}`}
          className="absolute inset-0 -outline-offset-4 transition-colors hover:bg-white/15"
        />
      )}
    </motion.li>
  )
}
