import { Link } from '@tanstack/react-router'
import { PostTransaction } from '@/features/transactions/post-transaction'
import { buttonClass } from '@/shared/ui/button'
import { Page } from '@/shared/ui/page'

const ACCOUNTS_NEEDED = 2

export const FirstSteps = ({ accountCount }: { accountCount: number }) => (
  <Page
    title="Open the books."
    description="Start with the places where your money sits and comes from, such as Bank and Sales. Then post the first transaction between them."
  >
    <div className="flex flex-wrap gap-2">
      {accountCount >= ACCOUNTS_NEEDED && <PostTransaction />}
      <Link
        to="/accounts"
        className={buttonClass({
          variant: accountCount < ACCOUNTS_NEEDED ? 'primary' : 'secondary',
        })}
      >
        Go to accounts
      </Link>
    </div>
  </Page>
)
