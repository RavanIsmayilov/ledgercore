const CODES = ['USD', 'EUR', 'AZN', 'GBP', 'TRY'] as const

const names = new Intl.DisplayNames('en', { type: 'currency' })

export const CURRENCY_OPTIONS = CODES.map((value) => ({
  value: value as string,
  label: `${value}, ${names.of(value)}`,
}))

export const DEFAULT_CURRENCY = CODES[0] as string
