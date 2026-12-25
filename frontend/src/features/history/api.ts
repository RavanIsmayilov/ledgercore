import { useQuery } from '@tanstack/react-query'
import { useMemo } from 'react'
import { type Page, usePages } from '@/shared/api/page'
import { inWorkspace } from '@/shared/api/workspace'

export interface AuditEvent {
  id: string
  actorId?: string
  action: string
  entityType: string
  entityId?: string
  metadata?: Record<string, unknown>
  createdAt: string
}

interface Member {
  userId: string
  userEmail: string
}

export const useHistory = () => usePages<AuditEvent>(['history'], '/audit-events')

export function useMemberEmails() {
  const { data } = useQuery({
    queryKey: ['members'],
    queryFn: ({ signal }) => inWorkspace<Page<Member>>('/memberships?size=200', { signal }),
  })
  return useMemo(() => {
    const emails = new Map(data?.content.map(({ userId, userEmail }) => [userId, userEmail]))
    return (id?: string) => (id && emails.get(id)) ?? 'Someone'
  }, [data])
}
