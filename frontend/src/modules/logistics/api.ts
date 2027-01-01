import { api, query, type Paged } from '../../shared/api'
import type { Shipment, ShipmentDetail } from './types'

/** Logistics' calls to the backend. Hooks use these; pages never do. */
export const logisticsApi = {
  shipments: (status: string) => api<Paged<Shipment>>(`/logistics/shipments${query({ status })}`),
  shipment: (id: string) => api<ShipmentDetail>(`/logistics/shipments/${id}`),
  /** Orders' address, for the order number. */
  order: (id: string) => api<{ id: string; orderNumber: string }>(`/orders/orders/${id}`),
}
