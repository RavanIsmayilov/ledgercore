import { cn } from '@/shared/lib/cn'

const fade =
  'transition duration-150 data-ending-style:opacity-0 data-starting-style:opacity-0 data-ending-style:scale-98 data-starting-style:scale-98'

export const popupClass = cn(
  'z-50 origin-(--transform-origin) rounded-2xl bg-card p-1.5 shadow-popup outline-none',
  fade,
)

export const popupItemClass =
  'flex cursor-pointer items-center justify-between gap-6 rounded-[10px] px-3 py-2 outline-none select-none data-disabled:cursor-not-allowed data-disabled:text-edge data-highlighted:bg-canvas'

export const dialogClass = cn(
  'fixed top-1/2 left-1/2 z-40 max-h-[calc(100dvh-2rem)] w-[calc(100vw-2rem)] max-w-lg -translate-1/2 overflow-y-auto rounded-card bg-card p-6 shadow-popup sm:p-8',
  fade,
)
