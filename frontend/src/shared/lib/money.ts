const UNITS_PER_WHOLE = 10_000
const AMOUNT = /^\d{1,12}(\.\d{1,4})?$/

const number = new Intl.NumberFormat('en-US', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 4,
})

export const toUnits = (amount: number) => Math.round(amount * UNITS_PER_WHOLE)

export const fromUnits = (units: number) => units / UNITS_PER_WHOLE

export const formatUnits = (units: number) => number.format(fromUnits(units))

export function parseUnits(text: string): number | null {
  const plain = text.replace(/[\s,]/g, '')
  return AMOUNT.test(plain) ? toUnits(Number(plain)) : null
}

export const plainAmount = (units: number) => fromUnits(units).toFixed(4)
