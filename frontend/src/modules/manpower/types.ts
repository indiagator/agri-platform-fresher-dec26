/** The shapes Manpower's web addresses answer (docs/contracts.md, sections 3.6 and 6). */

/** JobView. Pay is shown, never invoiced. */
export interface Job {
  id: string; companyId: string; title: string; skill: string; city: string; state: string; country: string
  startsOn: string; endsOn: string; peopleNeeded: number; payMinor: number; currency: string
  payPer: 'DAY' | 'MONTH'; status: 'OPEN' | 'CLOSED'
}

export interface Worker {
  id: string; userId: string; fullName: string; skills: string[]; languages: string[]
  city: string; state: string; country: string; availableFrom: string; availableTo: string
}
