import { Link, useLocation } from '@tanstack/react-router'
import { useEffect, useRef } from 'react'
import { useWorkspace } from '@/shared/api/session'
import { Logo } from '@/shared/ui/logo'
import { navigationFor } from './navigation'
import { WorkspaceMenu } from './workspace-menu'

function useVisibleActiveLink() {
  const navigation = useRef<HTMLElement>(null)
  const { pathname } = useLocation()
  useEffect(() => {
    const active = navigation.current?.querySelector(`a[href="/${pathname.split('/')[1]}"]`)
    active?.scrollIntoView({ block: 'nearest', inline: 'center' })
  }, [pathname])
  return navigation
}

export function AppHeader() {
  const navigation = useVisibleActiveLink()
  const { role } = useWorkspace()
  return (
    <header className="mx-auto flex w-full max-w-360 flex-wrap items-center justify-between gap-x-6 px-4 py-3.5 sm:px-12">
      <Link to="/" aria-label="LedgerCore">
        <Logo />
      </Link>
      <nav
        ref={navigation}
        aria-label="Main"
        className="flex overflow-x-auto [scrollbar-width:none] max-md:order-last max-md:-mx-4 max-md:mt-2 max-md:w-[calc(100%+2rem)] max-md:px-4 md:mr-auto"
      >
        {navigationFor(role).map(({ to, label }) => (
          <Link
            key={label}
            to={to}
            activeOptions={{ exact: to === '/' }}
            className="rounded-full px-4 py-2 font-semibold whitespace-nowrap text-body transition-colors hover:text-ink"
            activeProps={{ className: 'bg-card text-ink' }}
          >
            {label}
          </Link>
        ))}
      </nav>
      <WorkspaceMenu />
    </header>
  )
}
