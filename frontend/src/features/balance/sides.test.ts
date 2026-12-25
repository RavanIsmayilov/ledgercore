import { expect, test } from 'vitest'
import { type BalancedAccount, balanceOf } from './sides'

const account = (name: string, currentDebit: number, currentCredit: number): BalancedAccount => ({
  id: name,
  name,
  currency: 'USD',
  currentDebit,
  currentCredit,
})

test('an account stands on the side where it has more', () => {
  const { debit, credit, difference } = balanceOf(
    [account('Bank', 500, 120.5), account('Rent', 20, 0), account('Sales', 0, 399.5)],
    'USD',
  )
  expect(debit.segments.map(({ name, units }) => [name, units])).toEqual([
    ['Bank', 3_795_000],
    ['Rent', 200_000],
  ])
  expect(credit.total).toBe(debit.total)
  expect(difference).toBe(0)
})

test('a missing amount shows up as the difference', () => {
  expect(balanceOf([account('Bank', 95, 0), account('Sales', 0, 100)], 'USD').difference).toBe(
    50_000,
  )
})

test('small accounts are gathered when there are many', () => {
  const accounts = Array.from({ length: 8 }, (_, index) => account(`A${index}`, 10 + index, 0))
  const { segments, total } = balanceOf(accounts, 'USD').debit
  expect(segments).toHaveLength(5)
  expect(segments.at(-1)).toMatchObject({ name: '4 more accounts' })
  expect(segments.reduce((units, segment) => units + segment.units, 0)).toBe(total)
})

test('other currencies are left out', () => {
  const euros = { ...account('Bank EUR', 10, 0), currency: 'EUR' }
  expect(balanceOf([euros], 'USD')).toMatchObject({ isEmpty: true, accountCount: 0 })
})
