export type Direction = 'DEBIT' | 'CREDIT'

export type TransactionStatus = 'POSTED' | 'REVERSED'

export interface Entry {
  id: string
  accountId: string
  direction: Direction
  amount: number
  currency: string
}

export interface Transaction {
  id: string
  reference: string
  externalReference?: string
  description?: string
  status: TransactionStatus
  effectiveAt: string
  entries: Entry[]
}

export interface NewEntry {
  accountId: string
  direction: Direction
  amount: string
  currency: string
}

export interface NewTransaction {
  description: string
  entries: NewEntry[]
}

export interface TransactionFilter {
  text?: string
  status?: TransactionStatus
  accountId?: string
}
