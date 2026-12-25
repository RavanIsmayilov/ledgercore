import {
  keepPreviousData,
  type UseInfiniteQueryResult,
  useInfiniteQuery,
} from '@tanstack/react-query'
import { inWorkspace } from './workspace'

export interface Page<T> {
  content: T[]
  page: number
  totalElements: number
  last: boolean
}

export interface PagedRows<T> {
  rows: T[]
  total: number
}

export type PagedQuery<T> = UseInfiniteQueryResult<PagedRows<T>, Error>

const PAGE_SIZE = 20

export const usePages = <T>(
  queryKey: unknown[],
  path: string,
  filter: Record<string, string> = {},
): PagedQuery<T> =>
  useInfiniteQuery({
    queryKey: [...queryKey, filter],
    initialPageParam: 0,
    placeholderData: keepPreviousData,
    queryFn: ({ pageParam, signal }) => {
      const query = new URLSearchParams({ size: `${PAGE_SIZE}`, page: `${pageParam}`, ...filter })
      return inWorkspace<Page<T>>(`${path}?${query}`, { signal })
    },
    getNextPageParam: ({ last, page }) => (last ? undefined : page + 1),
    select: ({ pages }) => ({
      rows: pages.flatMap(({ content }) => content),
      total: pages[0]?.totalElements ?? 0,
    }),
  })
