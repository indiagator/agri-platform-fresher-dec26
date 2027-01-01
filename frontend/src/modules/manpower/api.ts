import { api, query, type Paged } from '../../shared/api'
import type { Job, Worker } from './types'

export interface JobFilters { q?: string; country?: string; status?: string }
export interface WorkerFilters { skill?: string; country?: string }

/** Manpower's calls to the backend. Hooks use these; pages never do. */
export const manpowerApi = {
  jobs: (filters: JobFilters) => api<Paged<Job>>(`/manpower/jobs${query({ ...filters })}`),
  job: (id: string) => api<Job>(`/manpower/jobs/${id}`),
  workers: (filters: WorkerFilters) => api<Paged<Worker>>(`/manpower/workers${query({ ...filters })}`),
  worker: (id: string) => api<Worker>(`/manpower/workers/${id}`),
  /** Core's address, for the employer's name. */
  company: (id: string) => api<{ id: string; name: string }>(`/core/companies/${id}`),
}
