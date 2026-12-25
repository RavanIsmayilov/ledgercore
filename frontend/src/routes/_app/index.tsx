import { createFileRoute } from '@tanstack/react-router'
import { OverviewPage } from '@/features/balance/overview-page'

export const Route = createFileRoute('/_app/')({ component: OverviewPage })
