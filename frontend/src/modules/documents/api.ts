import { api, query, type Paged } from '../../shared/api'
import type { DocumentType, OrderName, TradeDocument } from './types'

/** Documents' calls to the backend. Hooks use these; pages never do. */
export const documentsApi = {
  documents: (orderId: string, status: string) =>
    api<Paged<TradeDocument>>(`/documents/trade-documents${query({ orderId, status, size: '50' })}`),
  document: (id: string) => api<TradeDocument>(`/documents/trade-documents/${id}`),
  types: () => api<Paged<DocumentType>>('/documents/document-types'),
  /** Orders' list, to choose an order and show its number. */
  orders: () => api<Paged<OrderName>>('/orders/orders?size=50'),
}
