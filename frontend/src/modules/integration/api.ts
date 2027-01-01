import { api, query } from '../../shared/api'
import type { Dashboard, SearchAnswer } from './types'

/** Integration's calls to the backend. Hooks use these; pages never do. */
export const integrationApi = {
  dashboard: () => api<Dashboard>('/integration/dashboard'),
  search: (q: string) => api<SearchAnswer>(`/integration/search${query({ q })}`),
}
