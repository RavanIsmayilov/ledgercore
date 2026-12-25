import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useMemo } from 'react'
import type { Page } from '@/shared/api/page'
import { inWorkspace } from '@/shared/api/workspace'
import type { Account, NewAccount } from './types'

const ALL_ACCOUNTS = '/accounts?size=1000&sort=createdAt'

export type AccountAction = 'freeze' | 'unfreeze' | 'close'

export const useAccounts = () =>
  useQuery({
    queryKey: ['accounts'],
    queryFn: ({ signal }) => inWorkspace<Page<Account>>(ALL_ACCOUNTS, { signal }),
    select: ({ content }) => content,
  })

export function useAccountNames() {
  const { data } = useAccounts()
  return useMemo(() => {
    const names = new Map(data?.map(({ id, name }) => [id, name]))
    return (id: string) => names.get(id) ?? 'Unknown account'
  }, [data])
}

export function useCreateAccount() {
  const client = useQueryClient()
  return useMutation({
    mutationFn: (account: NewAccount) =>
      inWorkspace<Account>('/accounts', { method: 'POST', body: account }),
    onSuccess: () => client.invalidateQueries(),
  })
}

export function useChangeAccount(accountId: string) {
  const client = useQueryClient()
  return useMutation({
    mutationFn: (action: AccountAction) =>
      inWorkspace<Account>(`/accounts/${accountId}/${action}`, { method: 'POST' }),
    onSuccess: () => client.invalidateQueries(),
  })
}
