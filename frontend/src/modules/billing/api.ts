import { api, query, type Paged } from '../../shared/api'
import type { Invoice, InvoiceDetail, Statement } from './types'

/** Billing's calls to the backend. Hooks use these; pages never do. */
export const billingApi = {
  invoices: (paymentStatus: string) => api<Paged<Invoice>>(`/billing/invoices${query({ paymentStatus })}`),
  invoice: (id: string) => api<InvoiceDetail>(`/billing/invoices/${id}`),
  statement: () => api<Statement>('/billing/statement'),
}
