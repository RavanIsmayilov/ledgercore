import { Link } from '@tanstack/react-router'
import { type Column, DataTable } from '@/shared/ui/data-table'
import { AccountBalance } from './account-balance'
import { AccountStatusBadge } from './account-status'
import { type Account, TYPE_LABELS } from './types'

const COLUMNS: Column<Account>[] = [
  {
    header: 'Account',
    className: 'max-md:basis-full',
    cell: ({ id, name }) => (
      <Link
        to="/accounts/$accountId"
        params={{ accountId: id }}
        className="font-semibold underline-offset-4 hover:underline"
      >
        {name}
      </Link>
    ),
  },
  { header: 'Type', className: 'text-body', cell: ({ type }) => TYPE_LABELS[type] },
  {
    header: 'Code',
    className: 'text-body max-lg:hidden',
    cell: ({ code }) => code,
  },
  { header: 'Status', cell: ({ status }) => <AccountStatusBadge status={status} /> },
  {
    header: 'Balance',
    className: 'md:text-right max-md:ml-auto',
    cell: (account) => <AccountBalance account={account} />,
  },
]

export const AccountTable = ({ accounts }: { accounts: Account[] }) => (
  <DataTable label="Accounts" rows={accounts} rowKey={({ id }) => id} columns={COLUMNS} />
)
