import { useEffect, useState } from 'react'
import { machineryApi, type BookingFilters, type MachineFilters } from './api'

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

export const useMachines = (f: MachineFilters) =>
  useLoad(() => machineryApi.machines(f).then(page => page.items), [f.q, f.country])

export const useMachine = (id: string) => useLoad(() => machineryApi.machine(id), [id])

export const useBookings = (f: BookingFilters) =>
  useLoad(() => machineryApi.bookings(f).then(page => page.items), [f.machineId, f.status])

/** A booking with its machine, for the booking page. */
export const useBooking = (id: string) =>
  useLoad(async () => {
    const booking = await machineryApi.booking(id)
    const machine = await machineryApi.machine(booking.machineId).catch(() => null)
    return { booking, machineName: machine?.name ?? 'The machine' }
  }, [id])

/** Company id to name. Unknown ids show as they are. */
export function useCompanyNames() {
  const { data } = useLoad(() => machineryApi.companies().then(page => new Map(page.items.map(c => [c.id, c.name]))), [])
  return (id: string) => data?.get(id) ?? id
}

/** Days booked, the first and last day both counted: 1 to 5 March is 5 days. */
export function days(startsOn: string, endsOn: string) {
  return Math.round((Date.parse(endsOn) - Date.parse(startsOn)) / 86_400_000) + 1
}
