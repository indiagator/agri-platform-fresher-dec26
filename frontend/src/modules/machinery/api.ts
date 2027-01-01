import { api, query, type Paged } from '../../shared/api'
import type { Booking, Machine } from './types'

export interface MachineFilters { q?: string; country?: string }
export interface BookingFilters { machineId?: string; status?: string }

/** Machinery's calls to the backend. Hooks use these; pages never do. */
export const machineryApi = {
  machines: (filters: MachineFilters) => api<Paged<Machine>>(`/machinery/machines${query({ ...filters })}`),
  machine: (id: string) => api<Machine>(`/machinery/machines/${id}`),
  bookings: (filters: BookingFilters) => api<Paged<Booking>>(`/machinery/bookings${query({ ...filters })}`),
  booking: (id: string) => api<Booking>(`/machinery/bookings/${id}`),
  /** Core's list, to show company names instead of ids. */
  companies: () => api<Paged<{ id: string; name: string }>>('/core/companies?size=50'),
}
