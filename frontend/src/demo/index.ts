import { replaceTransport } from '@/shared/api/http'
import { readSession, writeSession } from '@/shared/api/session'
import { Problem } from './problem'
import { DEMO_SESSION, matchRoute } from './routes'
import { createSampleLedger } from './sample-ledger'

const API_ROOT = '/api/v1'
const LATENCY_MS = 120

const wait = (milliseconds: number) => new Promise((resolve) => setTimeout(resolve, milliseconds))

export function startDemo() {
  const ledger = createSampleLedger(Date.now())
  if (!readSession()) writeSession(DEMO_SESSION)

  replaceTransport(async (url, { method = 'GET', body }) => {
    await wait(LATENCY_MS)
    const { pathname, searchParams: query } = new URL(url, location.origin)
    try {
      const { handler, params } = matchRoute(method, pathname.slice(API_ROOT.length))
      const result = handler({
        ledger,
        params,
        query,
        body: body ? JSON.parse(String(body)) : null,
      })
      return Response.json(result ?? {})
    } catch (error) {
      if (!(error instanceof Problem)) throw error
      return Response.json({ detail: error.message }, { status: error.status })
    }
  })
}
