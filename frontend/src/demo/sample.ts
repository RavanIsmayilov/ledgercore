import type { AccountType } from '@/features/accounts/types'
import type { Direction } from '@/features/transactions/types'
import data from './caspian-coffee.json'

interface SampleEntry {
  account: string
  side: Direction
  amount: string
}

interface SampleTransaction {
  minutesAgo: number
  description: string
  entries: SampleEntry[]
  reversedBecause?: string
}

interface Sample {
  company: { name: string; baseCurrency: string }
  accounts: { name: string; type: AccountType }[]
  transactions: SampleTransaction[]
}

export const sample = data as Sample
