import { Badge, type Tone } from '@/shared/ui/badge'
import type { AccountStatus } from './types'

const LOOKS: Record<AccountStatus, { label: string; tone: Tone }> = {
  ACTIVE: { label: 'Active', tone: 'good' },
  FROZEN: { label: 'Frozen', tone: 'bad' },
  CLOSED: { label: 'Closed', tone: 'plain' },
}

export const AccountStatusBadge = ({ status }: { status: AccountStatus }) => (
  <Badge tone={LOOKS[status].tone}>{LOOKS[status].label}</Badge>
)
