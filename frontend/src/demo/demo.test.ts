import { expect, test } from 'vitest'
import { balanceOf } from '@/features/balance/sides'
import { formatUnits } from '@/shared/lib/money'
import type { DemoLedger } from './ledger'
import { createSampleLedger } from './sample-ledger'

const start = () => createSampleLedger(Date.parse('2026-01-01T12:00:00Z'))

const totals = (ledger: DemoLedger) => {
  const { debit, credit } = balanceOf(ledger.state.accounts, 'USD')
  return [formatUnits(debit.total), formatUnits(credit.total)]
}

test('the sample books balance', () => {
  expect(totals(start())).toEqual(['89,356.30', '89,356.30'])
})

test('a reversal brings the balances back', () => {
  const ledger = start()
  const [bank, inventory] = ledger.state.accounts.map(({ id }) => id)
  const { id } = ledger.post({
    description: 'New grinder',
    entries: [
      { accountId: inventory ?? '', direction: 'DEBIT', amount: '900', currency: 'USD' },
      { accountId: bank ?? '', direction: 'CREDIT', amount: '900', currency: 'USD' },
    ],
  })
  const before = ledger.account(bank ?? '').currentCredit
  ledger.reverse(id, 'Wrong shop')
  expect(ledger.account(bank ?? '').currentCredit).toBe(before)
  expect(totals(ledger)).toEqual(['89,356.30', '89,356.30'])
  expect(() => ledger.reverse(id, 'Again')).toThrow('Only POSTED transactions can be reversed')
})

test('a check finds a damaged balance and a rebuild repairs it', () => {
  const ledger = start()
  const { id } = ledger.damage()
  const failed = ledger.check()
  expect(failed.discrepancyCount).toBe(1)
  expect(ledger.state.discrepancies[failed.id]).toMatchObject([{ accountId: id }])
  ledger.rebuild(id)
  expect(ledger.check().discrepancyCount).toBe(0)
})
