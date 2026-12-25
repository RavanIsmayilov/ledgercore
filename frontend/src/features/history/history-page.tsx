import { useAccountNames } from '@/features/accounts/api'
import { formatDateTime } from '@/shared/lib/time'
import { Card } from '@/shared/ui/card'
import { type Column, DataTable } from '@/shared/ui/data-table'
import { Page } from '@/shared/ui/page'
import { PagedList } from '@/shared/ui/paged-list'
import { type AuditEvent, useHistory, useMemberEmails } from './api'
import { describeEvent } from './describe-event'

export function HistoryPage() {
  const events = useHistory()
  const nameOf = useAccountNames()
  const emailOf = useMemberEmails()
  const columns: Column<AuditEvent>[] = [
    {
      header: 'What happened',
      className: 'font-semibold max-md:basis-full',
      cell: (event) => describeEvent(event, nameOf),
    },
    { header: 'Who', className: 'text-body', cell: ({ actorId }) => emailOf(actorId) },
    {
      header: 'Time',
      className: 'text-body whitespace-nowrap md:text-right max-md:ml-auto',
      cell: ({ createdAt }) => formatDateTime(createdAt),
    },
  ]
  return (
    <Page
      title="History"
      description="Who did what, and when. The database refuses to change or delete these records."
    >
      <Card>
        <PagedList query={events} empty={null}>
          {(rows) => (
            <DataTable label="History" rows={rows} rowKey={({ id }) => id} columns={columns} />
          )}
        </PagedList>
      </Card>
    </Page>
  )
}
