import { useEffect, useState } from 'react'
import { ordersApi } from './api'
import type { OrderPapers } from './types'

/** What a page gets from a loading hook: nothing yet (loading), the data, or an error message. */
export interface Loaded<T> { data?: T; error?: string }

/** Calls `load` when the page opens and again when any of `inputs` changes; an older answer never overwrites a newer one. */
function useLoad<T>(load: () => Promise<T>, inputs: unknown[]): Loaded<T> {
  const [state, setState] = useState<Loaded<T>>({})
  useEffect(() => {
    let current = true
    setState({})
    load().then(
      data => { if (current) setState({ data }) },
      (e: Error) => { if (current) setState({ error: e.message }) },
    )
    return () => { current = false }
  }, inputs)
  return state
}

export const useOrders = (status: string) => useLoad(() => ordersApi.orders(status).then(page => page.items), [status])

export const useOrder = (id: string) => useLoad(() => ordersApi.order(id), [id])

export const useEnquiries = (status: string) => useLoad(() => ordersApi.enquiries(status).then(page => page.items), [status])

export const useEnquiry = (id: string) => useLoad(() => ordersApi.enquiry(id), [id])

/** Company id to name, for every company this person can see. Unknown ids show as they are. */
export function useCompanyNames() {
  const { data } = useLoad(() => ordersApi.companies().then(page => new Map(page.items.map(c => [c.id, c.name]))), [])
  return (id: string) => data?.get(id) ?? id
}

/** The order's papers, shipment and invoice, from Documents, Logistics and Billing. Each may be missing. */
export const useOrderRelated = (orderId: string) =>
  useLoad(async () => {
    const [papers, shipments, invoices] = await Promise.all([
      ordersApi.papers(orderId), ordersApi.shipments(orderId), ordersApi.invoices(orderId),
    ])
    const summary: OrderPapers = { total: papers.total, missing: papers.items.filter(d => d.status === 'MISSING').length }
    return { papers: summary, shipment: shipments.items[0], invoice: invoices.items[0] }
  }, [orderId])
