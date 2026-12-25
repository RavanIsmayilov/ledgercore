import { useState } from 'react'
import { Card } from '@/shared/ui/card'
import { EmptyState } from '@/shared/ui/empty-state'
import { Page } from '@/shared/ui/page'
import { PostTransaction } from './post-transaction'
import { TransactionFilters } from './transaction-filters'
import { TransactionList } from './transaction-list'
import type { TransactionFilter } from './types'

export function TransactionsPage() {
  const [filter, setFilter] = useState<TransactionFilter>({})
  const isFiltered = Boolean(filter.text || filter.status)
  return (
    <Page
      title="Transactions"
      description="A posted transaction never changes. To correct one, reverse it."
      actions={<PostTransaction />}
    >
      <Card>
        <TransactionFilters filter={filter} onChange={setFilter} />
        <TransactionList
          filter={filter}
          empty={
            <EmptyState title={isFiltered ? 'Nothing matches' : 'No transactions yet'}>
              {isFiltered
                ? 'Try a shorter search or show all transactions.'
                : 'Post the first one to move money between two accounts.'}
            </EmptyState>
          }
        />
      </Card>
    </Page>
  )
}
