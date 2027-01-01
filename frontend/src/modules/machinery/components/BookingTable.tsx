import { Link } from 'react-router-dom'
import { date, money } from '../../../shared/api'
import { days } from '../hooks'
import type { Booking } from '../types'

/** Bookings as a table; used by the bookings page and by a machine's page. */
export default function BookingTable({ bookings, renterName }: { bookings: Booking[]; renterName: (id: string) => string }) {
  if (bookings.length === 0) return <p>No bookings.</p>
  return (
    <table>
      <thead><tr><th>Dates</th><th>Renter</th><th className="amount">Days</th><th className="amount">Total</th><th>Status</th></tr></thead>
      <tbody>
        {bookings.map(b => (
          <tr key={b.id}>
            <td><Link to={`/machinery/bookings/${b.id}`}>{date(b.startsOn)} to {date(b.endsOn)}</Link></td>
            <td>{renterName(b.renterCompanyId)}</td>
            <td className="amount">{days(b.startsOn, b.endsOn)}</td>
            <td className="amount">{money(b.totalMinor, b.currency)}</td>
            <td><span className="status">{b.status}</span></td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
