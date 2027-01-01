import { useEffect, useState } from 'react'
import { logisticsApi } from './api'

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

export const useShipments = (status: string) => useLoad(() => logisticsApi.shipments(status).then(page => page.items), [status])

/** A shipment with its steps, oldest first, and its order's number. */
export const useShipment = (id: string) =>
  useLoad(async () => {
    const shipment = await logisticsApi.shipment(id)
    const order = await logisticsApi.order(shipment.orderId).catch(() => null)
    const steps = [...shipment.steps].sort((a, b) => a.happenedAt.localeCompare(b.happenedAt))
    return { shipment, steps, orderNumber: order?.orderNumber ?? 'the order' }
  }, [id])
