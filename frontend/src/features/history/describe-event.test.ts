import { expect, test } from 'vitest'
import type { AuditEvent } from './api'
import { describeEvent } from './describe-event'

const event = (action: string, metadata = {}): AuditEvent => ({
  id: '1',
  action,
  entityType: 'ACCOUNT',
  entityId: 'bank',
  metadata,
  createdAt: '2026-01-01T00:00:00Z',
})

test.each([
  [event('ACCOUNT_FROZEN'), 'Froze Bank'],
  [event('TRANSACTION_POSTED', { reference: 'TX-1' }), 'Posted TX-1'],
  [event('TRANSACTION_POSTED', { reference: 'TX-1', description: 'Rent' }), 'Posted Rent'],
  [event('RECONCILIATION_COMPLETED', { discrepancyCount: 0 }), 'Checked every account, all match'],
  [
    event('RECONCILIATION_COMPLETED', { discrepancyCount: 1 }),
    'Checked every account and found 1 difference',
  ],
  [event('SOMETHING_NEW'), 'Something new'],
])('%# is described in words', (audited, text) => {
  expect(describeEvent(audited, () => 'Bank')).toBe(text)
})
