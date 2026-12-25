import { useHasRole } from '@/shared/api/session'
import { Card } from '@/shared/ui/card'
import { EmptyState } from '@/shared/ui/empty-state'
import { Page } from '@/shared/ui/page'
import { QueryBoundary } from '@/shared/ui/query-boundary'
import { AccountTable } from './account-table'
import { useAccounts } from './api'
import { NewAccount } from './new-account-dialog'

export function AccountsPage() {
  const accounts = useAccounts()
  const canManage = useHasRole('OWNER', 'ADMIN')
  return (
    <Page
      title="Accounts"
      description="Every place where money comes from or goes to."
      actions={canManage && <NewAccount />}
    >
      <Card>
        <QueryBoundary query={accounts}>
          {(rows) =>
            rows.length > 0 ? (
              <AccountTable accounts={rows} />
            ) : (
              <EmptyState title="No accounts yet">
                A transaction needs at least two. Bank and Sales are a good start.
              </EmptyState>
            )
          }
        </QueryBoundary>
      </Card>
    </Page>
  )
}
