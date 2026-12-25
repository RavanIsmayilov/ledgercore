import type { ReactNode } from 'react'

interface PageProps {
  title: string
  description?: ReactNode
  actions?: ReactNode
  children: ReactNode
}

export const Page = ({ title, description, actions, children }: PageProps) => (
  <main className="mx-auto grid w-full max-w-360 gap-7 px-4 pt-6 pb-16 sm:px-12 sm:pt-10">
    <header className="flex flex-wrap items-end justify-between gap-x-10 gap-y-5">
      <div>
        <h1 className="headline text-[52px] leading-[0.9] sm:text-[72px]">{title}</h1>
        {description && <p className="mt-4 max-w-xl text-lg text-body">{description}</p>}
      </div>
      {actions && <div className="flex flex-wrap gap-2">{actions}</div>}
    </header>
    {children}
  </main>
)
