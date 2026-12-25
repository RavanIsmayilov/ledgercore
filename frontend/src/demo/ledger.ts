import type { AccountAction } from '@/features/accounts/api'
import type { Account, AccountStatus, NewAccount } from '@/features/accounts/types'
import { netUnits } from '@/features/balance/sides'
import type { Check, Discrepancy } from '@/features/checks/api'
import type { NewEntry, NewTransaction, Transaction } from '@/features/transactions/types'
import { fromUnits, toUnits } from '@/shared/lib/money'
import { Problem } from './problem'
import { DEMO_USER, type DemoState, emptyState, newCode } from './state'

const OUTCOMES: Record<AccountAction, { status: AccountStatus; event: string }> = {
  freeze: { status: 'FROZEN', event: 'ACCOUNT_FROZEN' },
  unfreeze: { status: 'ACTIVE', event: 'ACCOUNT_UNFROZEN' },
  close: { status: 'CLOSED', event: 'ACCOUNT_CLOSED' },
}

const DAMAGE = 500

const add = (one: number, other: number) => fromUnits(toUnits(one) + toUnits(other))

export class DemoLedger {
  readonly state: DemoState = emptyState()

  record(action: string, entityId: string, metadata: Record<string, unknown>, at: Date) {
    this.state.events.unshift({
      id: crypto.randomUUID(),
      actorId: DEMO_USER.userId,
      action,
      entityType: action.split('_')[0] ?? action,
      entityId,
      metadata,
      createdAt: at.toISOString(),
    })
  }

  openAccount({ name, type, currency }: NewAccount, at = new Date()) {
    const account: Account = {
      id: crypto.randomUUID(),
      code: newCode('AC', 10),
      name,
      type,
      currency,
      status: 'ACTIVE',
      currentDebit: 0,
      currentCredit: 0,
    }
    this.state.accounts.push(account)
    this.record('ACCOUNT_CREATED', account.id, { code: account.code }, at)
    return account
  }

  account(id: string) {
    const account = this.state.accounts.find((candidate) => candidate.id === id)
    if (!account) throw new Problem(404, `Account not found: ${id}`)
    return account
  }

  changeAccount(id: string, action: AccountAction) {
    const account = this.account(id)
    if (action === 'close' && netUnits(account) !== 0) {
      throw new Problem(422, 'Cannot close an account with a non-zero net balance')
    }
    const { status, event } = OUTCOMES[action]
    account.status = status
    this.record(event, id, {}, new Date())
    return account
  }

  post(draft: NewTransaction, at = new Date()) {
    const transaction = this.write(draft, at)
    const { id, reference, description } = transaction
    this.record('TRANSACTION_POSTED', id, { reference, description }, at)
    return transaction
  }

  reverse(id: string, reason: string, at = new Date()) {
    const original = this.state.transactions.find((transaction) => transaction.id === id)
    if (original?.status !== 'POSTED') {
      throw new Problem(422, 'Only POSTED transactions can be reversed')
    }
    const entries = original.entries.map(({ accountId, amount, currency, direction }) => ({
      accountId,
      currency,
      amount: String(amount),
      direction: direction === 'DEBIT' ? ('CREDIT' as const) : ('DEBIT' as const),
    }))
    const reversal = this.write(
      { description: `Reversal: ${reason}`, entries },
      at,
      original.reference,
    )
    original.status = 'REVERSED'
    this.record('TRANSACTION_REVERSED', reversal.id, { reason }, at)
    return reversal
  }

  check(at = new Date()) {
    const discrepancies = this.state.accounts.flatMap((account) => this.compare(account))
    const check: Check = {
      id: crypto.randomUUID(),
      accountsChecked: this.state.accounts.length,
      discrepancyCount: discrepancies.length,
      startedAt: at.toISOString(),
    }
    this.state.checks.unshift(check)
    this.state.discrepancies[check.id] = discrepancies
    const { id, discrepancyCount } = check
    this.record('RECONCILIATION_COMPLETED', id, { discrepancyCount }, at)
    return check
  }

  rebuild(id: string) {
    const { debit, credit } = this.sumEntries(id)
    Object.assign(this.account(id), { currentDebit: debit, currentCredit: credit })
    this.record('ACCOUNT_PROJECTION_REBUILT', id, {}, new Date())
  }

  damage() {
    const [account] = this.state.accounts
    if (!account) throw new Problem(422, 'There is no account yet')
    account.currentDebit = add(account.currentDebit, DAMAGE)
    return account
  }

  private write({ description, entries }: NewTransaction, at: Date, externalReference?: string) {
    this.refuseUnbalanced(entries)
    this.refuseBlocked(entries)
    const transaction: Transaction = {
      id: crypto.randomUUID(),
      reference: newCode('TX', 14),
      externalReference,
      description,
      status: 'POSTED',
      effectiveAt: at.toISOString(),
      entries: entries.map((entry) => ({
        ...entry,
        id: crypto.randomUUID(),
        amount: Number(entry.amount),
      })),
    }
    this.move(transaction)
    this.state.transactions.unshift(transaction)
    return transaction
  }

  private refuseUnbalanced(entries: NewEntry[]) {
    const difference = entries.reduce(
      (total, { direction, amount }) =>
        total + toUnits(Number(amount)) * (direction === 'DEBIT' ? 1 : -1),
      0,
    )
    if (difference !== 0) throw new Problem(422, 'The two sides of the transaction are not equal')
  }

  private refuseBlocked(entries: NewEntry[]) {
    const blocked = entries
      .map(({ accountId }) => this.account(accountId))
      .find(({ status }) => status !== 'ACTIVE')
    if (blocked) throw new Problem(422, `${blocked.name} does not accept transactions`)
  }

  private move({ entries }: Transaction) {
    for (const { accountId, direction, amount } of entries) {
      const account = this.account(accountId)
      if (direction === 'DEBIT') account.currentDebit = add(account.currentDebit, amount)
      else account.currentCredit = add(account.currentCredit, amount)
    }
  }

  private sumEntries(accountId: string) {
    const sums = { debit: 0, credit: 0 }
    for (const entry of this.state.transactions.flatMap(({ entries }) => entries)) {
      if (entry.accountId !== accountId) continue
      if (entry.direction === 'DEBIT') sums.debit = add(sums.debit, entry.amount)
      else sums.credit = add(sums.credit, entry.amount)
    }
    return sums
  }

  private compare({ id, currentDebit, currentCredit }: Account): Discrepancy[] {
    const { debit, credit } = this.sumEntries(id)
    if (debit === currentDebit && credit === currentCredit) return []
    return [
      {
        id: crypto.randomUUID(),
        accountId: id,
        expectedDebit: debit,
        expectedCredit: credit,
        actualDebit: currentDebit,
        actualCredit: currentCredit,
      },
    ]
  }
}
