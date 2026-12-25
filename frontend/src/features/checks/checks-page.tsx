import { BreakBalance } from '@/features/demo/break-balance'
import { isDemo } from '@/shared/lib/demo'
import { Card } from '@/shared/ui/card'
import { EmptyState } from '@/shared/ui/empty-state'
import { Page } from '@/shared/ui/page'
import { QueryBoundary } from '@/shared/ui/query-boundary'
import { useChecks } from './api'
import { CheckButton } from './check-button'
import { CheckHistory } from './check-history'
import { LatestCheck } from './latest-check'

export function ChecksPage() {
  const checks = useChecks()
  return (
    <Page
      title="Checks"
      description="A check adds up every entry again and compares the sums with the balances of the accounts."
      actions={<CheckButton variant="primary" />}
    >
      {isDemo && <BreakBalance />}
      <QueryBoundary query={checks}>
        {({ rows: [latest] }) =>
          latest ? (
            <>
              <LatestCheck check={latest} />
              <CheckHistory checks={checks} />
            </>
          ) : (
            <Card>
              <EmptyState title="Nothing is checked yet">
                Run the first check to see whether every balance is right.
              </EmptyState>
            </Card>
          )
        }
      </QueryBoundary>
    </Page>
  )
}
