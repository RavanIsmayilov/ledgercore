import { expect, test } from 'vitest'
import { formatUnits, parseUnits, plainAmount, toUnits } from './money'

test.each([
  ['1200', 12_000_000],
  ['1,200.50', 12_005_000],
  ['0.0001', 1],
  [' 7 ', 70_000],
])('%j is read as %i units', (text, units) => {
  expect(parseUnits(text)).toBe(units)
})

test.each(['', '-5', '1.23456', 'ten', '1e5'])('%j is not an amount', (text) => {
  expect(parseUnits(text)).toBeNull()
})

test('sums stay exact', () => {
  expect(toUnits(0.1) + toUnits(0.2)).toBe(toUnits(0.3))
})

test('amounts are written with at least two decimals', () => {
  expect(formatUnits(893_563_000)).toBe('89,356.30')
  expect(formatUnits(12_345)).toBe('1.2345')
  expect(plainAmount(12_345)).toBe('1.2345')
})
