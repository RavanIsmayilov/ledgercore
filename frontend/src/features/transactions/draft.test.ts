import { expect, test } from 'vitest'
import { type DraftLine, emptyLine, toTransaction, totalsOf, withAmount } from './draft'

const line = (accountId: string | null, debit: string, credit: string): DraftLine => ({
  ...emptyLine(),
  accountId,
  debit,
  credit,
})

const sale = {
  description: ' Order 1042 ',
  lines: [line('bank', '1,182', ''), line('fees', '18', ''), line('sales', '', '1200')],
}

test('a balanced draft becomes a transaction', () => {
  expect(toTransaction(sale, 'USD')).toEqual({
    description: 'Order 1042',
    entries: [
      { accountId: 'bank', direction: 'DEBIT', amount: '1182.0000', currency: 'USD' },
      { accountId: 'fees', direction: 'DEBIT', amount: '18.0000', currency: 'USD' },
      { accountId: 'sales', direction: 'CREDIT', amount: '1200.0000', currency: 'USD' },
    ],
  })
})

test('an unused line is left out', () => {
  const draft = { ...sale, lines: [...sale.lines, emptyLine()] }
  expect(toTransaction(draft, 'USD')?.entries).toHaveLength(3)
})

test.each([
  ['the sides differ', [line('bank', '10', ''), line('sales', '', '9.99')]],
  ['an account is missing', [line('bank', '10', ''), line(null, '', '10')]],
  ['an amount is not a number', [line('bank', '10', ''), line('sales', '', 'ten')]],
  ['there is one line', [line('bank', '', '')]],
])('a draft is not ready when %s', (_, lines) => {
  expect(toTransaction({ ...sale, lines }, 'USD')).toBeNull()
})

test('a line has an amount on one side only', () => {
  const moved = withAmount(line('bank', '10', ''), 'credit', '4')
  expect(moved).toMatchObject({ debit: '', credit: '4' })
  expect(totalsOf({ ...sale, lines: [moved] })).toEqual({
    debit: 0,
    credit: 40_000,
    difference: -40_000,
  })
})
