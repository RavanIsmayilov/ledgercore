import { CheckButton } from '@/features/checks/check-button'
import { PostTransaction } from '@/features/transactions/post-transaction'
import { formatUnits } from '@/shared/lib/money'
import { countOf } from '@/shared/lib/words'
import type { Balance } from './sides'

function wordsFor({ difference, accountCount }: Balance) {
  if (difference === 0) {
    return {
      title: 'The books balance.',
      text: `Every amount is written twice, once on each side. Both sides of all ${countOf(accountCount, 'account')} add up to the same total.`,
    }
  }
  return {
    title: 'The books are off.',
    text: `One side is ${formatUnits(difference)} larger than the other. Check every account to find the balance that does not match its entries.`,
  }
}

export function BalanceSummary({ balance }: { balance: Balance }) {
  const { title, text } = wordsFor(balance)
  return (
    <div>
      <h1 className="headline text-[64px] leading-[0.86] sm:text-[88px] xl:text-[104px]">
        {title}
      </h1>
      <p className="mt-7 max-w-117 text-xl leading-normal text-body">{text}</p>
      <div className="mt-8 flex flex-wrap gap-2">
        <PostTransaction />
        <CheckButton />
      </div>
    </div>
  )
}
