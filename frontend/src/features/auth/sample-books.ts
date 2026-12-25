import { type BalancedAccount, balanceOf } from '@/features/balance/sides'

const CURRENCY = 'USD'

const BALANCES: [name: string, debit: number, credit: number][] = [
  ['Bank', 48_210, 0],
  ['Cost of goods', 21_300, 0],
  ['Inventory', 12_400, 0],
  ['Rent', 7_446.3, 0],
  ['Sales', 0, 58_200],
  ["Owner's capital", 0, 15_000],
  ['VAT payable', 0, 11_640],
  ['Suppliers', 0, 4_516.3],
]

const accounts = BALANCES.map(
  ([name, currentDebit, currentCredit]): BalancedAccount => ({
    id: name,
    name,
    currency: CURRENCY,
    currentDebit,
    currentCredit,
  }),
)

export const sampleBooks = balanceOf(accounts, CURRENCY)
