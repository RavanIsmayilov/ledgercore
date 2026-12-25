import { countOf } from '@/shared/lib/words'
import type { AuditEvent } from './api'

type NameOf = (accountId: string) => string

type Describe = (metadata: Record<string, unknown>, account: string) => string

const sentenceCase = (action: string) => {
  const words = action.toLowerCase().replaceAll('_', ' ')
  return words.charAt(0).toUpperCase() + words.slice(1)
}

const DESCRIPTIONS: Record<string, Describe> = {
  TENANT_CREATED: ({ name }) => `Opened the books of ${name}`,
  ACCOUNT_CREATED: (_, account) => `Opened the account ${account}`,
  ACCOUNT_FROZEN: (_, account) => `Froze ${account}`,
  ACCOUNT_UNFROZEN: (_, account) => `Unfroze ${account}`,
  ACCOUNT_CLOSED: (_, account) => `Closed ${account}`,
  ACCOUNT_PROJECTION_REBUILT: (_, account) => `Rebuilt the balance of ${account}`,
  TRANSACTION_POSTED: ({ description, reference }) => `Posted ${description ?? reference}`,
  TRANSACTION_REVERSED: ({ reason }) => `Reversed a transaction: ${reason}`,
  RECONCILIATION_COMPLETED: ({ discrepancyCount }) =>
    Number(discrepancyCount) === 0
      ? 'Checked every account, all match'
      : `Checked every account and found ${countOf(Number(discrepancyCount), 'difference')}`,
  MEMBER_INVITED: ({ role }) => `Added a member as ${String(role).toLowerCase()}`,
  MEMBER_ROLE_CHANGED: ({ newRole }) => `Made a member ${String(newRole).toLowerCase()}`,
}

export function describeEvent({ action, entityId, metadata = {} }: AuditEvent, nameOf: NameOf) {
  const describe = DESCRIPTIONS[action]
  return describe ? describe(metadata, entityId ? nameOf(entityId) : '') : sentenceCase(action)
}
