import type { PagedQuery } from '@/shared/api/page'
import { formatDateTime } from '@/shared/lib/time'
import { countOf } from '@/shared/lib/words'
import { Badge } from '@/shared/ui/badge'
import { Card } from '@/shared/ui/card'
import { type Column, DataTable } from '@/shared/ui/data-table'
import { PagedList } from '@/shared/ui/paged-list'
import type { Check } from './api'

const COLUMNS: Column<Check>[] = [
  { header: 'Time', cell: ({ startedAt }) => formatDateTime(startedAt) },
  {
    header: 'Checked',
    className: 'text-body',
    cell: ({ accountsChecked }) => countOf(accountsChecked, 'account'),
  },
  {
    header: 'Result',
    className: 'md:text-right max-md:ml-auto',
    cell: ({ discrepancyCount }) =>
      discrepancyCount === 0 ? (
        <Badge tone="good">All match</Badge>
      ) : (
        <Badge tone="bad">{countOf(discrepancyCount, 'difference')}</Badge>
      ),
  },
]

export const CheckHistory = ({ checks }: { checks: PagedQuery<Check> }) => (
  <Card title="Every check">
    <PagedList query={checks} empty={null}>
      {(rows) => <DataTable label="Checks" rows={rows} rowKey={({ id }) => id} columns={COLUMNS} />}
    </PagedList>
  </Card>
)
