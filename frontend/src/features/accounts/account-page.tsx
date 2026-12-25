import { TransactionList } from '@/features/transactions/transaction-list'
import { Card } from '@/shared/ui/card'
import { EmptyState } from '@/shared/ui/empty-state'
import { Page } from '@/shared/ui/page'
import { QueryBoundary } from '@/shared/ui/query-boundary'
import { AccountActions } from './account-actions'
import { AccountBalance } from './account-balance'
import { AccountStatusBadge } from './account-status'
import { useAccounts } from './api'
import { type Account, TYPE_LABELS } from './types'

const AccountFacts = ({ account }: { account: Account }) => (
  <span className="flex flex-wrap items-center gap-x-4 gap-y-2">
    <span className="text-2xl text-ink">
      <AccountBalance account={account} />
    </span>
    <span>{TYPE_LABELS[account.type]}</span>
    <span>{account.code}</span>
    <AccountStatusBadge status={account.status} />
  </span>
)

export function AccountPage({ accountId }: { accountId: string }) {
  const accounts = useAccounts()
  return (
    <QueryBoundary query={accounts}>
      {(rows) => {
        const account = rows.find(({ id }) => id === accountId)
        if (!account) return <Page title="There is no such account">{null}</Page>
        return (
          <Page
            title={account.name}
            description={<AccountFacts account={account} />}
            actions={<AccountActions account={account} />}
          >
            <Card title="Transactions">
              <TransactionList
                filter={{ accountId }}
                empty={
                  <EmptyState title="Nothing here yet">
                    Transactions that touch this account appear here.
                  </EmptyState>
                }
              />
            </Card>
          </Page>
        )
      }}
    </QueryBoundary>
  )
}
