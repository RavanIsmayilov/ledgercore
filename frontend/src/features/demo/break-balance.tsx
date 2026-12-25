import { useMutation, useQueryClient } from '@tanstack/react-query'
import { inWorkspace } from '@/shared/api/workspace'
import { Button } from '@/shared/ui/button'
import { useNotify } from '@/shared/ui/toaster'

export function BreakBalance() {
  const client = useQueryClient()
  const notify = useNotify()
  const damage = useMutation({
    mutationFn: () => inWorkspace<{ name: string }>('/demo/damage', { method: 'POST' }),
    onSuccess: ({ name }) => {
      notify.success(`The balance of ${name} is changed. Now run a check.`)
      return client.invalidateQueries()
    },
    onError: notify.error,
  })
  return (
    <aside className="flex flex-wrap items-center justify-between gap-4 rounded-card border border-dashed border-edge p-5 sm:px-7">
      <p className="max-w-xl text-body">
        Want to see a check fail? Change one balance without an entry, the way a bug or a manual
        edit in the database would.
      </p>
      <Button variant="outline" busy={damage.isPending} onClick={() => damage.mutate()}>
        Damage a balance
      </Button>
    </aside>
  )
}
