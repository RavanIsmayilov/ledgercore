import { useState } from 'react'
import { useAccountNames } from '@/features/accounts/api'
import { TransactionDialog } from './transaction-dialog'
import { TransactionRow } from './transaction-row'
import type { Transaction } from './types'

export function TransactionRows({ transactions }: { transactions: Transaction[] }) {
  const [opened, setOpened] = useState<Transaction | null>(null)
  const nameOf = useAccountNames()
  return (
    <>
      <ul>
        {transactions.map((transaction) => (
          <TransactionRow
            key={transaction.id}
            transaction={transaction}
            nameOf={nameOf}
            onOpen={() => setOpened(transaction)}
          />
        ))}
      </ul>
      {opened && (
        <TransactionDialog transaction={opened} nameOf={nameOf} onClose={() => setOpened(null)} />
      )}
    </>
  )
}
