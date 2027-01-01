/** The shapes Machinery's web addresses answer (docs/contracts.md, sections 3.7 and 6). */

/** MachineView */
export interface Machine {
  id: string; companyId: string; name: string; type: string; condition: string; city: string; country: string
  pricePerDayMinor: number; currency: string; status: 'ACTIVE' | 'HIDDEN'
}

export type BookingStatus = 'REQUESTED' | 'ACCEPTED' | 'DECLINED' | 'CANCELLED'

/** BookingView. `totalMinor` is the price per day times the days, the first and last day both counted. Shown, never invoiced. */
export interface Booking {
  id: string; machineId: string; renterCompanyId: string; startsOn: string; endsOn: string
  totalMinor: number; currency: string; status: BookingStatus
}
