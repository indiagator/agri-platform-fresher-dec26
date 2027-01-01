import { api, query, type Paged } from '../../shared/api'
import type { Enquiry, Order, OrderInvoice, OrderShipment } from './types'

/** Orders' calls to the backend. Hooks use these; pages never do. */
export const ordersApi = {
  orders: (status: string) => api<Paged<Order>>(`/orders/orders${query({ status })}`),
  order: (id: string) => api<Order>(`/orders/orders/${id}`),
  enquiries: (status: string) => api<Paged<Enquiry>>(`/orders/enquiries${query({ status })}`),
  enquiry: (id: string) => api<Enquiry>(`/orders/enquiries/${id}`),

  /** Core's list, to show company names instead of ids. */
  companies: () => api<Paged<{ id: string; name: string }>>('/core/companies?size=50'),

  /** The order page asks the other modules from the browser; the Orders backend never calls them (contracts.md section 6). */
  papers: (orderId: string) => api<Paged<{ status: string }>>(`/documents/trade-documents${query({ orderId, size: '50' })}`),
  shipments: (orderId: string) => api<Paged<OrderShipment>>(`/logistics/shipments${query({ orderId })}`),
  invoices: (orderId: string) => api<Paged<OrderInvoice>>(`/billing/invoices${query({ orderId })}`),
}
