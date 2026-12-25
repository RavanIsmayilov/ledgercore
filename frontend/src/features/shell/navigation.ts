import type { LinkProps } from '@tanstack/react-router'
import type { Role } from '@/shared/api/session'

interface NavItem {
  to: LinkProps['to']
  label: string
  roles?: Role[]
}

const REVIEWERS: Role[] = ['OWNER', 'ADMIN', 'AUDITOR']

const NAV_ITEMS: NavItem[] = [
  { to: '/', label: 'Overview' },
  { to: '/transactions', label: 'Transactions' },
  { to: '/accounts', label: 'Accounts' },
  { to: '/checks', label: 'Checks', roles: REVIEWERS },
  { to: '/history', label: 'History', roles: REVIEWERS },
]

export const navigationFor = (role: Role) =>
  NAV_ITEMS.filter(({ roles }) => !roles || roles.includes(role))
