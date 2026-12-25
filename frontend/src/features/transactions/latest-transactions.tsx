import { QueryBoundary } from '@/shared/ui/query-boundary'
import { useTransactions } from './api'
import { TransactionRows } from './transaction-rows'

const SHOWN = 5

export function LatestTransactions() {
  const transactions = useTransactions()
  return (
    <QueryBoundary query={transactions}>
      {({ rows }) => <TransactionRows transactions={rows.slice(0, SHOWN)} />}
    </QueryBoundary>
  )
}
