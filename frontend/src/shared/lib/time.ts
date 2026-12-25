const time = new Intl.DateTimeFormat('en-GB', { hour: '2-digit', minute: '2-digit' })
const day = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short' })
const full = new Intl.DateTimeFormat('en-GB', { dateStyle: 'medium', timeStyle: 'short' })

export const formatDateTime = (instant: string) => full.format(new Date(instant))

export function formatWhen(instant: string, now = new Date()) {
  const date = new Date(instant)
  return date.toDateString() === now.toDateString() ? time.format(date) : day.format(date)
}
