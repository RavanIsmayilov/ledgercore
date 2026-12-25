import { createFileRoute } from '@tanstack/react-router'
import { AccountPage } from '@/features/accounts/account-page'

export const Route = createFileRoute('/_app/accounts/$accountId')({
  component: () => <AccountPage accountId={Route.useParams().accountId} />,
})
