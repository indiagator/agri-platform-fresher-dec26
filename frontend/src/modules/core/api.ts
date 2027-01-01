import { api, query, type Paged } from '../../shared/api'
import type { Company, Me, Notification, SignedIn } from './types'

/** Core's calls to the backend. Hooks use these; pages never do. */
export const coreApi = {
  me: () => api<Me>('/core/me'),
  login: (email: string, password: string) => api<SignedIn>('/core/login', { method: 'POST', body: { email, password } }),
  companies: (q: string) => api<Paged<Company>>(`/core/companies${query({ q })}`),
  company: (id: string) => api<Company>(`/core/companies/${id}`),
  notifications: () => api<Paged<Notification>>('/core/notifications'),
}
