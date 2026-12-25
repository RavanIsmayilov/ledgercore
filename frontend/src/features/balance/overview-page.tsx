import { Link } from '@tanstack/react-router'
import { useAccounts } from '@/features/accounts/api'
import { LatestTransactions } from '@/features/transactions/latest-transactions'
import { useWorkspace } from '@/shared/api/session'
import { Card } from '@/shared/ui/card'
import { QueryBoundary } from '@/shared/ui/query-boundary'
import { BalanceColumns } from './balance-columns'
import { BalanceSummary } from './balance-summary'
import { FirstSteps } from './first-steps'
import { balanceOf } from './sides'

const AllTransactions = () => (
  <Link to="/transactions" className="font-semibold underline underline-offset-4">
    See all
  </Link>
)

export function OverviewPage() {
  const accounts = useAccounts()
  const { baseCurrency } = useWorkspace()
  return (
    <QueryBoundary query={accounts}>
      {(rows) => {
        const balance = balanceOf(rows, baseCurrency)
        if (balance.isEmpty) return <FirstSteps accountCount={balance.accountCount} />
        return (
          <main className="mx-auto grid w-full max-w-360 gap-10 px-4 pt-6 pb-16 sm:px-12 lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)] lg:gap-x-16">
            <BalanceSummary balance={balance} />
            <BalanceColumns balance={balance} linked />
            <Card title="Latest" actions={<AllTransactions />} className="lg:col-span-2">
              <LatestTransactions />
            </Card>
          </main>
        )
      }}
    </QueryBoundary>
  )
}
