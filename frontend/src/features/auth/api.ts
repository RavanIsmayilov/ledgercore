import { publicRequest } from '@/shared/api/http'
import { type Tokens, type Workspace, writeSession } from '@/shared/api/session'

interface Credentials {
  email: string
  password: string
}

interface Registration extends Credentials {
  fullName: string
}

export interface NewWorkspace {
  name: string
  baseCurrency: string
}

const SLUG_LENGTH = 40

const login = (credentials: Credentials) =>
  publicRequest<Tokens>('/auth/login', { method: 'POST', body: credentials })

const bearer = ({ accessToken }: Tokens) => ({ Authorization: `Bearer ${accessToken}` })

const slugify = (name: string) => {
  const base = name
    .toLowerCase()
    .normalize('NFKD')
    .replace(/[^a-z0-9]+/g, '-')
    .slice(0, SLUG_LENGTH)
    .replace(/^-|-$/g, '')
  return `${base || 'company'}-${crypto.randomUUID().slice(0, 6)}`
}

async function openFirstWorkspace(tokens: Tokens) {
  const [workspace] = await publicRequest<Workspace[]>('/tenants', { headers: bearer(tokens) })
  if (!workspace) return 'needs-workspace' as const
  const { accessToken, refreshToken } = tokens
  writeSession({ accessToken, refreshToken, workspace })
  return 'signed-in' as const
}

export const signIn = async (credentials: Credentials) =>
  openFirstWorkspace(await login(credentials))

export async function createWorkspace(credentials: Credentials, workspace: NewWorkspace) {
  const tokens = await login(credentials)
  await publicRequest('/tenants', {
    method: 'POST',
    headers: bearer(tokens),
    body: { ...workspace, slug: slugify(workspace.name) },
  })
  await openFirstWorkspace(tokens)
}

export const register = (registration: Registration) =>
  publicRequest('/auth/register', { method: 'POST', body: registration })

export async function signOut(refreshToken: string) {
  writeSession(null)
  await publicRequest('/auth/logout', { method: 'POST', body: { refreshToken } })
}
