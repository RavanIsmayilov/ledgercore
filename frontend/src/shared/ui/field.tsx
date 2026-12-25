import { type ComponentProps, type ReactNode, useId } from 'react'
import { cn } from '@/shared/lib/cn'

export const controlClass = cn(
  'w-full rounded-control border border-edge bg-card px-3.5 transition placeholder:text-muted',
  'hover:border-ink aria-invalid:border-alarm',
)

interface FieldProps {
  label: string
  hint?: ReactNode
  error?: string
  className?: string
  children: (control: {
    id: string
    'aria-invalid': boolean
    'aria-describedby': string
  }) => ReactNode
}

export function Field({ label, hint, error, className, children }: FieldProps) {
  const id = useId()
  const noteId = `${id}-note`
  return (
    <div className={cn('grid gap-1.5', className)}>
      <label htmlFor={id} className="font-medium">
        {label}
      </label>
      {children({ id, 'aria-invalid': Boolean(error), 'aria-describedby': noteId })}
      {(error || hint) && (
        <p id={noteId} className={cn('text-sm', error ? 'text-alarm' : 'text-body')}>
          {error ?? hint}
        </p>
      )}
    </div>
  )
}

interface TextFieldProps extends ComponentProps<'input'> {
  label: string
  hint?: ReactNode
  error?: string
}

export function TextField({ label, hint, error, className, ...input }: TextFieldProps) {
  return (
    <Field label={label} hint={hint} error={error}>
      {(control) => (
        <input {...control} {...input} className={cn(controlClass, 'h-11', className)} />
      )}
    </Field>
  )
}
