import type { AccountAction } from '@/features/accounts/api'
import type { NewAccount } from '@/features/accounts/types'
import type { NewTransaction, Transaction } from '@/features/transactions/types'
import type { Page } from '@/shared/api/page'
import type { Session, Workspace } from '@/shared/api/session'
import type { DemoLedger } from './ledger'
import { Problem } from './problem'
import { sample } from './sample'
import { DEMO_USER } from './state'

interface DemoRequest {
  ledger: DemoLedger
  params: Record<string, string>
  query: URLSearchParams
  body: unknown
}

type Handler = (request: DemoRequest) => unknown

const WORKSPACE: Workspace = { id: 'demo', role: 'OWNER', ...sample.company }

const TOKENS = { accessToken: 'demo', refreshToken: 'demo' }

export const DEMO_SESSION: Session = { ...TOKENS, workspace: WORKSPACE }

function pageOf<T>(rows: T[], query: URLSearchParams): Page<T> {
  const size = Number(query.get('size') ?? 20)
  const page = Number(query.get('page') ?? 0)
  const end = (page + 1) * size
  return {
    content: rows.slice(page * size, end),
    page,
    totalElements: rows.length,
    last: end >= rows.length,
  }
}

function matches(transaction: Transaction, query: URLSearchParams) {
  const text = (query.get('text') ?? '').trim().toLowerCase()
  const status = query.get('status')
  const accountId = query.get('accountId')
  const { reference, description = '', externalReference = '', entries } = transaction
  return (
    `${reference}\n${description}\n${externalReference}`.toLowerCase().includes(text) &&
    (!status || transaction.status === status) &&
    (!accountId || entries.some((entry) => entry.accountId === accountId))
  )
}

const id = ({ params }: DemoRequest) => params.id ?? ''

const ROUTES: Record<string, Handler> = {
  'POST /auth/register': () => ({}),
  'POST /auth/login': () => TOKENS,
  'POST /auth/logout': () => ({}),
  'GET /tenants': () => [WORKSPACE],
  'POST /tenants': () => WORKSPACE,
  'GET /tenants/demo/accounts': ({ ledger, query }) => pageOf(ledger.state.accounts, query),
  'POST /tenants/demo/accounts': ({ ledger, body }) => ledger.openAccount(body as NewAccount),
  'POST /tenants/demo/accounts/:id/:action': (request) =>
    request.ledger.changeAccount(id(request), request.params.action as AccountAction),
  'GET /tenants/demo/transactions': ({ ledger, query }) => {
    const found = ledger.state.transactions.filter((transaction) => matches(transaction, query))
    return pageOf(found, query)
  },
  'POST /tenants/demo/transactions': ({ ledger, body }) => ledger.post(body as NewTransaction),
  'POST /tenants/demo/transactions/:id/reversals': (request) =>
    request.ledger.reverse(id(request), (request.body as { reason: string }).reason),
  'GET /tenants/demo/reconciliation-runs': ({ ledger, query }) =>
    pageOf(ledger.state.checks, query),
  'POST /tenants/demo/reconciliation-runs': ({ ledger }) => ledger.check(),
  'GET /tenants/demo/reconciliation-runs/:id/discrepancies': (request) =>
    pageOf(request.ledger.state.discrepancies[id(request)] ?? [], request.query),
  'POST /tenants/demo/reconciliation-runs/accounts/:id/rebuild-projection': (request) =>
    request.ledger.rebuild(id(request)),
  'POST /tenants/demo/demo/damage': ({ ledger }) => ledger.damage(),
  'GET /tenants/demo/audit-events': ({ ledger, query }) => pageOf(ledger.state.events, query),
  'GET /tenants/demo/memberships': ({ query }) => pageOf([DEMO_USER], query),
}

const PATTERNS = Object.entries(ROUTES).map(([route, handler]) => ({
  pattern: new RegExp(`^${route.replace(/:(\w+)/g, '(?<$1>[^/]+)')}$`),
  handler,
}))

export function matchRoute(method: string, path: string) {
  for (const { pattern, handler } of PATTERNS) {
    const match = pattern.exec(`${method} ${path}`)
    if (match) return { handler, params: { ...match.groups } }
  }
  throw new Problem(404, 'There is no such address in the ledger API.')
}
