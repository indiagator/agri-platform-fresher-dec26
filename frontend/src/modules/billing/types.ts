/** The shapes Billing's web addresses answer (docs/contracts.md, sections 3.8 and 6). */

export type PaymentStatus = 'UNPAID' | 'PART_PAID' | 'PAID'

/** InvoiceView. `paidMinor` is payments less refunds; `issuedOn` and `dueOn` are null while DRAFT. */
export interface Invoice {
  id: string; invoiceNumber: string; orderId: string; sellerCompanyId: string; buyerCompanyId: string
  subtotalMinor: number; taxPercent: number; taxMinor: number; totalMinor: number; paidMinor: number; currency: string
  issuedOn: string | null; dueOn: string | null; status: 'DRAFT' | 'ISSUED'; paymentStatus: PaymentStatus
}

export interface InvoiceLine { description: string; quantity: number; unit: string; unitPriceMinor: number; lineTotalMinor: number }

export interface Payment { id: string; amountMinor: number; currency: string; paidOn: string; method: string; reference: string | null }

/** GET /billing/invoices/{id} adds the lines (goods and freight) and the payments. */
export interface InvoiceDetail extends Invoice { lines: InvoiceLine[]; payments: Payment[] }

/** The chosen company's statement, as buyer: balance = invoiced − paid + refunded. */
export interface Statement {
  companyId: string; currency: string; invoicedMinor: number; paidMinor: number; refundedMinor: number; balanceMinor: number
}
