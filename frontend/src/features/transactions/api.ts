import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useRef } from 'react'
import { usePages } from '@/shared/api/page'
import { inWorkspace } from '@/shared/api/workspace'
import type { NewTransaction, Transaction, TransactionFilter } from './types'

const chosen = (filter: TransactionFilter) =>
  Object.fromEntries(Object.entries(filter).filter(([, value]) => value))

export const useTransactions = (filter: TransactionFilter = {}) =>
  usePages<Transaction>(['transactions'], '/transactions', chosen(filter))

function useIdempotencyKeys() {
  const keys = useRef(new Map<string, string>())
  return (payload: unknown) => {
    const text = JSON.stringify(payload)
    const key = keys.current.get(text) ?? crypto.randomUUID()
    keys.current.set(text, key)
    return { 'Idempotency-Key': key }
  }
}

export function usePostTransaction() {
  const client = useQueryClient()
  const keyFor = useIdempotencyKeys()
  return useMutation({
    mutationFn: (transaction: NewTransaction) =>
      inWorkspace<Transaction>('/transactions', {
        method: 'POST',
        body: transaction,
        headers: keyFor(transaction),
      }),
    onSuccess: () => client.invalidateQueries(),
  })
}

export function useReverseTransaction(transactionId: string) {
  const client = useQueryClient()
  const keyFor = useIdempotencyKeys()
  return useMutation({
    mutationFn: (reason: string) =>
      inWorkspace<Transaction>(`/transactions/${transactionId}/reversals`, {
        method: 'POST',
        body: { reason },
        headers: keyFor(reason),
      }),
    onSuccess: () => client.invalidateQueries(),
  })
}
