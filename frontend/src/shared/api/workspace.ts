import { type RequestOptions, request } from './http'
import { readSession } from './session'

export const inWorkspace = <T>(path: string, options?: RequestOptions) =>
  request<T>(`/tenants/${readSession()?.workspace.id}${path}`, options)
