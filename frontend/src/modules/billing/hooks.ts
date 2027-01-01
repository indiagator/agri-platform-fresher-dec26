import { useEffect, useState } from 'react'
import { billingApi } from './api'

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

export const useInvoices = (paymentStatus: string) =>
  useLoad(() => billingApi.invoices(paymentStatus).then(page => page.items), [paymentStatus])

/** An invoice with what is still due worked out for the page. */
export const useInvoice = (id: string) =>
  useLoad(async () => {
    const invoice = await billingApi.invoice(id)
    return { invoice, dueMinor: invoice.totalMinor - invoice.paidMinor }
  }, [id])

export const useStatement = () => useLoad(billingApi.statement, [])
