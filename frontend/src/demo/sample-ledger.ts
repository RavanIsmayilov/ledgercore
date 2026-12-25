import { DemoLedger } from './ledger'
import { sample } from './sample'

const MINUTE = 60_000
const REVERSED_AFTER_MINUTES = 20
const CHECKED_MINUTES_AGO = [10_080, 2_880, 200]

export function createSampleLedger(now: number) {
  const ledger = new DemoLedger()
  const minutesAgo = (minutes: number) => new Date(now - minutes * MINUTE)
  const { company, accounts, transactions } = sample
  const opened = minutesAgo((transactions[0]?.minutesAgo ?? 0) + 60)

  ledger.record('TENANT_CREATED', 'demo', { name: company.name }, opened)
  const ids = new Map(
    accounts.map((account) => [
      account.name,
      ledger.openAccount({ ...account, currency: company.baseCurrency }, opened).id,
    ]),
  )

  for (const { description, entries, reversedBecause, minutesAgo: age } of transactions) {
    const { id } = ledger.post(
      {
        description,
        entries: entries.map(({ account, side, amount }) => ({
          accountId: ids.get(account) ?? '',
          direction: side,
          amount,
          currency: company.baseCurrency,
        })),
      },
      minutesAgo(age),
    )
    if (reversedBecause) {
      ledger.reverse(id, reversedBecause, minutesAgo(age - REVERSED_AFTER_MINUTES))
    }
  }

  for (const age of CHECKED_MINUTES_AGO) ledger.check(minutesAgo(age))
  ledger.state.events.sort((one, other) => other.createdAt.localeCompare(one.createdAt))
  return ledger
}
