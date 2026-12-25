import type { ReactNode } from 'react'
import { cn } from '@/shared/lib/cn'

const TONES = {
  good: 'bg-lime-mist text-forest',
  plain: 'bg-canvas text-body',
  bad: 'bg-alarm-mist text-alarm',
}

export type Tone = keyof typeof TONES

export const Badge = ({ tone, children }: { tone: Tone; children: ReactNode }) => (
  <span className={cn('rounded-full px-2.5 py-1 text-sm font-medium', TONES[tone])}>
    {children}
  </span>
)
