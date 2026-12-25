import { useNavigate } from '@tanstack/react-router'
import { useHasRole } from '@/shared/api/session'
import { Button } from '@/shared/ui/button'
import { useNotify } from '@/shared/ui/toaster'
import { useRunCheck } from './api'

interface CheckButtonProps {
  variant?: 'primary' | 'secondary'
}

export function CheckButton({ variant }: CheckButtonProps) {
  const canCheck = useHasRole('OWNER', 'ADMIN', 'AUDITOR')
  const navigate = useNavigate()
  const notify = useNotify()
  const check = useRunCheck()
  if (!canCheck) return null
  const run = () =>
    check.mutate(undefined, {
      onSuccess: () => navigate({ to: '/checks' }),
      onError: notify.error,
    })
  return (
    <Button variant={variant} busy={check.isPending} onClick={run}>
      Check every account
    </Button>
  )
}
