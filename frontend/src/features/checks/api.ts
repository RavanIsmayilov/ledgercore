import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { type Page, usePages } from '@/shared/api/page'
import { inWorkspace } from '@/shared/api/workspace'

export interface Check {
  id: string
  accountsChecked: number
  discrepancyCount: number
  startedAt: string
}

export interface Discrepancy {
  id: string
  accountId: string
  expectedDebit: number
  expectedCredit: number
  actualDebit: number
  actualCredit: number
}

const RUNS = '/reconciliation-runs'

const today = () => new Date().toISOString().slice(0, 10)

const runCheck = () =>
  inWorkspace<Check>(RUNS, {
    method: 'POST',
    body: { periodStart: today(), periodEnd: today() },
  })

export const useChecks = () => usePages<Check>(['checks'], RUNS)

export const useDiscrepancies = (checkId: string) =>
  useQuery({
    queryKey: ['checks', checkId, 'discrepancies'],
    queryFn: ({ signal }) =>
      inWorkspace<Page<Discrepancy>>(`${RUNS}/${checkId}/discrepancies?size=200`, { signal }),
    select: ({ content }) => content,
  })

export function useRunCheck() {
  const client = useQueryClient()
  return useMutation({ mutationFn: runCheck, onSuccess: () => client.invalidateQueries() })
}

export function useRebuildBalance() {
  const client = useQueryClient()
  return useMutation({
    mutationFn: async (accountId: string) => {
      await inWorkspace(`${RUNS}/accounts/${accountId}/rebuild-projection`, { method: 'POST' })
      return runCheck()
    },
    onSuccess: () => client.invalidateQueries(),
  })
}
