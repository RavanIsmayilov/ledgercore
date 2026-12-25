import { Menu } from '@base-ui/react/menu'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from '@tanstack/react-router'
import { Check, ChevronDown, LogOut } from 'lucide-react'
import { signOut } from '@/features/auth/api'
import { request } from '@/shared/api/http'
import { readSession, useWorkspace, type Workspace, writeSession } from '@/shared/api/session'
import { popupClass, popupItemClass } from '@/shared/ui/popup'

function useWorkspaceActions() {
  const client = useQueryClient()
  const navigate = useNavigate()
  return {
    open: (workspace: Workspace) => {
      const session = readSession()
      if (session) writeSession({ ...session, workspace })
      client.clear()
      return navigate({ to: '/', reloadDocument: true })
    },
    leave: async () => {
      const session = readSession()
      client.clear()
      if (session) await signOut(session.refreshToken).catch(() => undefined)
    },
  }
}

export function WorkspaceMenu() {
  const current = useWorkspace()
  const { open, leave } = useWorkspaceActions()
  const { data: workspaces = [current] } = useQuery({
    queryKey: ['workspaces'],
    queryFn: () => request<Workspace[]>('/tenants'),
  })
  return (
    <Menu.Root modal={false}>
      <Menu.Trigger className="flex min-w-0 items-center gap-1.5 rounded-full px-3 py-2 font-semibold text-body transition-colors hover:bg-card hover:text-ink data-popup-open:bg-card">
        <span className="truncate">{current.name}</span>
        <ChevronDown className="size-4 shrink-0" />
      </Menu.Trigger>
      <Menu.Portal>
        <Menu.Positioner sideOffset={8} align="end" className="z-50">
          <Menu.Popup className={`${popupClass} min-w-56`}>
            {workspaces.map((workspace) => (
              <Menu.Item
                key={workspace.id}
                className={popupItemClass}
                onClick={() => workspace.id !== current.id && open(workspace)}
              >
                {workspace.name}
                {workspace.id === current.id && <Check className="size-4" />}
              </Menu.Item>
            ))}
            <Menu.Separator className="mx-3 my-1.5 h-px bg-rule" />
            <Menu.Item className={popupItemClass} onClick={leave}>
              Sign out
              <LogOut className="size-4" />
            </Menu.Item>
          </Menu.Popup>
        </Menu.Positioner>
      </Menu.Portal>
    </Menu.Root>
  )
}
