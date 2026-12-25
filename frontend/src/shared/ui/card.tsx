import type { ReactNode } from 'react'
import { cn } from '@/shared/lib/cn'

interface CardProps {
  title?: string
  actions?: ReactNode
  className?: string
  children: ReactNode
}

export const Card = ({ title, actions, className, children }: CardProps) => (
  <section className={cn('rounded-card bg-card p-5 sm:px-7 sm:py-6', className)}>
    {title && (
      <header className="mb-3 flex items-center justify-between gap-4">
        <h2 className="heading text-2xl">{title}</h2>
        {actions}
      </header>
    )}
    {children}
  </section>
)
