import type { SideName } from '@/features/balance/sides'
import { parseUnits, plainAmount } from '@/shared/lib/money'
import type { NewTransaction } from './types'

export interface DraftLine {
  id: string
  accountId: string | null
  debit: string
  credit: string
}

export interface Draft {
  description: string
  lines: DraftLine[]
}

const MIN_LINES = 2

export const emptyLine = (): DraftLine => ({
  id: crypto.randomUUID(),
  accountId: null,
  debit: '',
  credit: '',
})

export const emptyDraft = (): Draft => ({ description: '', lines: [emptyLine(), emptyLine()] })

export const canRemoveLine = ({ lines }: Draft) => lines.length > MIN_LINES

export const withAmount = (line: DraftLine, side: SideName, text: string): DraftLine => ({
  ...line,
  debit: '',
  credit: '',
  [side]: text,
})

const totalOf = (lines: DraftLine[], side: SideName) =>
  lines.reduce((total, line) => total + (parseUnits(line[side]) ?? 0), 0)

export function totalsOf({ lines }: Draft) {
  const debit = totalOf(lines, 'debit')
  const credit = totalOf(lines, 'credit')
  return { debit, credit, difference: debit - credit }
}

const isUnused = ({ accountId, debit, credit }: DraftLine) => !accountId && !debit && !credit

function toEntry({ accountId, debit, credit }: DraftLine, currency: string) {
  const units = parseUnits(debit || credit)
  if (!accountId || !units) return null
  const direction = debit ? ('DEBIT' as const) : ('CREDIT' as const)
  return { accountId, direction, amount: plainAmount(units), currency }
}

export function toTransaction(draft: Draft, currency: string): NewTransaction | null {
  const description = draft.description.trim()
  const entries = draft.lines
    .filter((line) => !isUnused(line))
    .map((line) => toEntry(line, currency))
  const complete = entries.filter((entry) => entry !== null)
  const isComplete = complete.length === entries.length && complete.length >= MIN_LINES
  if (!description || !isComplete || totalsOf(draft).difference !== 0) return null
  return { description, entries: complete }
}
