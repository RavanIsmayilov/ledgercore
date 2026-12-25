import type { ReactNode } from 'react'

interface EmptyStateProps {
  title: string
  children: ReactNode
  action?: ReactNode
}

export const EmptyState = ({ title, children, action }: EmptyStateProps) => (
  <div className="grid justify-items-start gap-2 py-6">
    <h2 className="heading text-2xl">{title}</h2>
    <p className="max-w-md text-body">{children}</p>
    {action && <div className="mt-4">{action}</div>}
  </div>
)
