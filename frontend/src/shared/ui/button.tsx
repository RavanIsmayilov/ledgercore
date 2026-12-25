import { Button as BaseButton } from '@base-ui/react/button'
import type { ComponentProps } from 'react'
import { cn } from '@/shared/lib/cn'

const VARIANTS = {
  primary: 'bg-lime hover:bg-lime-light',
  secondary: 'bg-card hover:bg-lime-mist',
  outline: 'border border-edge hover:border-ink hover:bg-canvas',
  danger: 'bg-alarm text-white hover:brightness-115',
  quiet: 'text-body hover:bg-canvas hover:text-ink',
}

const SIZES = {
  small: 'h-9 px-4 text-[15px]',
  medium: 'h-12 px-6',
}

interface ButtonStyle {
  variant?: keyof typeof VARIANTS
  size?: keyof typeof SIZES
}

interface ButtonProps extends ComponentProps<typeof BaseButton>, ButtonStyle {
  busy?: boolean
}

export const buttonClass = (
  { variant = 'secondary', size = 'medium' }: ButtonStyle,
  className?: string,
) =>
  cn(
    'inline-flex shrink-0 items-center justify-center gap-2 rounded-full font-semibold whitespace-nowrap transition',
    'active:scale-97 disabled:cursor-not-allowed disabled:opacity-45 disabled:active:scale-100',
    VARIANTS[variant],
    SIZES[size],
    className,
  )

export const Button = ({
  variant,
  size,
  busy = false,
  disabled,
  className,
  ...props
}: ButtonProps) => (
  <BaseButton
    disabled={disabled || busy}
    aria-busy={busy}
    className={buttonClass({ variant, size }, className as string)}
    {...props}
  />
)
