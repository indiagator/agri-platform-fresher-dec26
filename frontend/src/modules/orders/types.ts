/** The shapes Orders' web addresses answer (docs/contracts.md, sections 3.3 and 6). */

export type OrderStatus = 'PLACED' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'

export interface OrderLine {
  productId: string; productName: string; quantity: number; unit: string; unitPriceMinor: number; lineTotalMinor: number
}

/** OrderView. `paidOn` is null until the invoice is fully paid; `createdAt` is when the order was placed. */
export interface Order {
  id: string; orderNumber: string; buyerCompanyId: string; sellerCompanyId: string; totalMinor: number; currency: string
  status: OrderStatus; paidOn: string | null; createdAt: string; lines: OrderLine[]
}

export interface Enquiry {
  id: string; productId: string; productName: string; buyerCompanyId: string; sellerCompanyId: string
  quantity: number; unit: string; message: string | null; status: 'OPEN' | 'QUOTED' | 'CLOSED'; createdAt: string
}

/** What the order page shows from other modules' addresses: only the fields it needs. */
export interface OrderPapers { total: number; missing: number }
export interface OrderShipment { id: string; status: string }
export interface OrderInvoice { id: string; invoiceNumber: string; status: string; paymentStatus: string }
