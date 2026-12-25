import type { Account } from '@/features/accounts/types'
import type { Check, Discrepancy } from '@/features/checks/api'
import type { AuditEvent } from '@/features/history/api'
import type { Transaction } from '@/features/transactions/types'

export interface DemoState {
  accounts: Account[]
  transactions: Transaction[]
  checks: Check[]
  discrepancies: Record<string, Discrepancy[]>
  events: AuditEvent[]
}

export const DEMO_USER = { userId: 'demo-user', userEmail: 'leyla@caspiancoffee.example' }

export const emptyState = (): DemoState => ({
  accounts: [],
  transactions: [],
  checks: [],
  discrepancies: {},
  events: [],
})

const CODE_ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'

const codeCharacter = () => CODE_ALPHABET[Math.floor(Math.random() * CODE_ALPHABET.length)]

export const newCode = (prefix: string, length: number) =>
  `${prefix}-${Array.from({ length }, codeCharacter).join('')}`
