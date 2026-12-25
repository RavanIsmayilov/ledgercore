import type { ReactNode } from 'react'
import { BalanceColumns } from '@/features/balance/balance-columns'
import { Logo } from '@/shared/ui/logo'
import { sampleBooks } from './sample-books'

interface AuthLayoutProps {
  title: string
  children: ReactNode
  footer: ReactNode
}

export const AuthLayout = ({ title, children, footer }: AuthLayoutProps) => (
  <main className="mx-auto grid min-h-dvh max-w-360 gap-x-20 px-4 py-6 sm:px-12 lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)]">
    <div className="flex flex-col">
      <Logo />
      <div className="my-auto w-full max-w-md py-10 max-lg:mx-auto">
        <h1 className="headline text-[56px] leading-[0.9] sm:text-[72px]">{title}</h1>
        <div className="mt-8">{children}</div>
        <p className="mt-6 text-body">{footer}</p>
      </div>
    </div>
    <div aria-hidden="true" className="my-auto max-lg:hidden">
      <BalanceColumns balance={sampleBooks} />
    </div>
  </main>
)
