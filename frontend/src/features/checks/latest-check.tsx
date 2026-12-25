import { formatDateTime } from '@/shared/lib/time'
import { countOf } from '@/shared/lib/words'
import { Card } from '@/shared/ui/card'
import type { Check } from './api'
import { DiscrepancyList } from './discrepancy-list'

const summaryOf = ({ discrepancyCount, accountsChecked }: Check) =>
  discrepancyCount === 0
    ? `All ${countOf(accountsChecked, 'account')} match their entries.`
    : `${discrepancyCount} of ${countOf(accountsChecked, 'account')} ${discrepancyCount === 1 ? 'does' : 'do'} not match.`

export function LatestCheck({ check }: { check: Check }) {
  const passed = check.discrepancyCount === 0
  return (
    <Card className={passed ? 'bg-lime' : undefined}>
      <h2 className="headline text-[36px] leading-none sm:text-[44px]">{summaryOf(check)}</h2>
      <p className={passed ? 'mt-3' : 'mt-3 mb-5 text-body'}>
        Checked <time dateTime={check.startedAt}>{formatDateTime(check.startedAt)}</time>
      </p>
      {!passed && <DiscrepancyList checkId={check.id} />}
    </Card>
  )
}
