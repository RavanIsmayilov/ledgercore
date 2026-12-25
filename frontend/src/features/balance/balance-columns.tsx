import { BalanceColumn } from './balance-column'
import type { Balance } from './sides'

interface BalanceColumnsProps {
  balance: Balance
  linked?: boolean
}

export function BalanceColumns({ balance, linked = false }: BalanceColumnsProps) {
  const { debit, credit } = balance
  const scale = Math.max(debit.total, credit.total)
  return (
    <div className="grid grid-cols-2 gap-1.5">
      <BalanceColumn side={debit} scale={scale} linked={linked} />
      <BalanceColumn side={credit} scale={scale} linked={linked} />
    </div>
  )
}
