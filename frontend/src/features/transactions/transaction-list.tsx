import type { ReactNode } from 'react'
import { PagedList } from '@/shared/ui/paged-list'
import { useTransactions } from './api'
import { TransactionRows } from './transaction-rows'
import type { TransactionFilter } from './types'

interface TransactionListProps {
  filter: TransactionFilter
  empty: ReactNode
}

export function TransactionList({ filter, empty }: TransactionListProps) {
  const transactions = useTransactions(filter)
  return (
    <PagedList query={transactions} empty={empty}>
      {(rows) => <TransactionRows transactions={rows} />}
    </PagedList>
  )
}
