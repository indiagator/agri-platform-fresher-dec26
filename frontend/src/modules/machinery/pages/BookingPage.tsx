import { Link, useParams } from 'react-router-dom'
import { date, money } from '../../../shared/api'
import { days, useBooking, useCompanyNames } from '../hooks'

export default function BookingPage() {
  const { id = '' } = useParams()
  const { data, error } = useBooking(id)
  const companyName = useCompanyNames()
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  const { booking: b, machineName } = data
  return (
    <>
      <p><Link to="/machinery/bookings">← All bookings</Link></p>
      <h2>{machineName}, {date(b.startsOn)} to {date(b.endsOn)} <span className="status">{b.status}</span></h2>
      <dl className="facts">
        <dt>Machine</dt><dd><Link to={`/machinery/machines/${b.machineId}`}>{machineName}</Link></dd>
        <dt>Renter</dt><dd>{companyName(b.renterCompanyId)}</dd>
        <dt>Days</dt><dd>{days(b.startsOn, b.endsOn)}</dd>
        <dt>Total</dt><dd>{money(b.totalMinor, b.currency)} (shown, never invoiced)</dd>
      </dl>
      <p><em>Group 6 adds the steps here: accept, decline, cancel.</em></p>
    </>
  )
}
