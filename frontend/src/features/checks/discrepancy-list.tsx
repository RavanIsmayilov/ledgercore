import { useAccountNames } from '@/features/accounts/api'
import { formatUnits, toUnits } from '@/shared/lib/money'
import { Button } from '@/shared/ui/button'
import { type Column, DataTable } from '@/shared/ui/data-table'
import { QueryBoundary } from '@/shared/ui/query-boundary'
import { useNotify } from '@/shared/ui/toaster'
import { type Discrepancy, useDiscrepancies, useRebuildBalance } from './api'

const netOf = (debit: number, credit: number) => toUnits(debit) - toUnits(credit)

const written = (units: number) =>
  `${formatUnits(Math.abs(units))} ${units < 0 ? 'credit' : 'debit'}`

const OnPhone = ({ children }: { children: string }) => (
  <span className="text-body md:hidden">{children} </span>
)

function RebuildButton({ accountId, name }: { accountId: string; name: string }) {
  const notify = useNotify()
  const rebuild = useRebuildBalance()
  const start = () =>
    rebuild.mutate(accountId, {
      onSuccess: () => notify.success(`${name} is rebuilt from its entries`),
      onError: notify.error,
    })
  return (
    <Button variant="primary" size="small" busy={rebuild.isPending} onClick={start}>
      Rebuild
    </Button>
  )
}

export function DiscrepancyList({ checkId }: { checkId: string }) {
  const discrepancies = useDiscrepancies(checkId)
  const nameOf = useAccountNames()
  const columns: Column<Discrepancy>[] = [
    {
      header: 'Account',
      className: 'font-semibold max-md:basis-full',
      cell: ({ accountId }) => nameOf(accountId),
    },
    {
      header: 'Entries add up to',
      cell: ({ expectedDebit, expectedCredit }) => (
        <>
          <OnPhone>Entries</OnPhone>
          {written(netOf(expectedDebit, expectedCredit))}
        </>
      ),
    },
    {
      header: 'Balance shows',
      className: 'text-alarm',
      cell: ({ actualDebit, actualCredit }) => (
        <>
          <OnPhone>Balance</OnPhone>
          {written(netOf(actualDebit, actualCredit))}
        </>
      ),
    },
    {
      header: 'Repair',
      className: 'md:text-right',
      cell: ({ accountId }) => <RebuildButton accountId={accountId} name={nameOf(accountId)} />,
    },
  ]
  return (
    <QueryBoundary query={discrepancies}>
      {(rows) => (
        <DataTable
          label="Accounts that differ"
          rows={rows}
          rowKey={({ id }) => id}
          columns={columns}
        />
      )}
    </QueryBoundary>
  )
}
