export const ACCOUNT_TYPES = ['ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE'] as const

export type AccountType = (typeof ACCOUNT_TYPES)[number]

export type AccountStatus = 'ACTIVE' | 'FROZEN' | 'CLOSED'

export interface Account {
  id: string
  code: string
  name: string
  type: AccountType
  currency: string
  status: AccountStatus
  currentDebit: number
  currentCredit: number
}

export interface NewAccount {
  name: string
  type: AccountType
  currency: string
}

export const TYPE_LABELS: Record<AccountType, string> = {
  ASSET: 'Asset',
  LIABILITY: 'Liability',
  EQUITY: 'Equity',
  REVENUE: 'Revenue',
  EXPENSE: 'Expense',
}

export const TYPE_HINTS: Record<AccountType, string> = {
  ASSET: 'What the company owns, such as cash and stock.',
  LIABILITY: 'What the company owes to others.',
  EQUITY: 'What the owners put in.',
  REVENUE: 'What the company earns.',
  EXPENSE: 'What the company spends to run.',
}
