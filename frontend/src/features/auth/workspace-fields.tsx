import type { ReactNode } from 'react'
import { Select } from '@/shared/ui/select'
import { CURRENCY_OPTIONS } from './currencies'

interface WorkspaceFieldsProps {
  nameField: ReactNode
  currency: string
  onCurrencyChange: (currency: string) => void
}

export const WorkspaceFields = ({
  nameField,
  currency,
  onCurrencyChange,
}: WorkspaceFieldsProps) => (
  <>
    {nameField}
    <Select
      label="Currency of the books"
      options={CURRENCY_OPTIONS}
      value={currency}
      onChange={onCurrencyChange}
    />
  </>
)
