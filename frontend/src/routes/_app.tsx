import { createFileRoute, Navigate, Outlet, redirect } from '@tanstack/react-router'
import { DemoNotice } from '@/features/demo/demo-notice'
import { AppHeader } from '@/features/shell/app-header'
import { readSession, useSession } from '@/shared/api/session'
import { isDemo } from '@/shared/lib/demo'

export const Route = createFileRoute('/_app')({
  beforeLoad: () => {
    if (!readSession()) throw redirect({ to: '/sign-in' })
  },
  component: AppLayout,
})

function AppLayout() {
  const session = useSession()
  if (!session) return <Navigate to="/sign-in" />
  return (
    <>
      {isDemo && <DemoNotice />}
      <AppHeader />
      <Outlet />
    </>
  )
}
