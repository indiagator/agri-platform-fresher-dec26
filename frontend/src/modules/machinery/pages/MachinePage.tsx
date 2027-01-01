import { Link, useParams } from 'react-router-dom'
import { money } from '../../../shared/api'
import BookingTable from '../components/BookingTable'
import { useBookings, useCompanyNames, useMachine } from '../hooks'

/** One machine and its bookings. */
export default function MachinePage() {
  const { id = '' } = useParams()
  const machine = useMachine(id)
  const bookings = useBookings({ machineId: id })
  const companyName = useCompanyNames()
  if (machine.error) return <p role="alert">{machine.error}</p>
  if (!machine.data) return <p>Loading…</p>
  const m = machine.data
  return (
    <>
      <p><Link to="/machinery/machines">← All machines</Link></p>
      <h2>{m.name} <span className="status">{m.status}</span></h2>
      <dl className="facts">
        <dt>Owner</dt><dd>{companyName(m.companyId)}</dd>
        <dt>Type</dt><dd>{m.type}, condition {m.condition}</dd>
        <dt>Place</dt><dd>{m.city}, {m.country}</dd>
        <dt>Price</dt><dd>{money(m.pricePerDayMinor, m.currency)} a day</dd>
      </dl>
      <h3>Bookings</h3>
      {bookings.error && <p role="alert">{bookings.error}</p>}
      {!bookings.data && !bookings.error && <p>Loading…</p>}
      {bookings.data && <BookingTable bookings={bookings.data} renterName={companyName} />}
      <p><em>Group 6 adds "Book" here: POST /machinery/machines/{'{id}'}/bookings.</em></p>
    </>
  )
}
