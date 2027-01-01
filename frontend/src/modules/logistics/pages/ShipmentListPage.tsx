import { useState } from 'react'
import { Link } from 'react-router-dom'
import { date, money } from '../../../shared/api'
import { useShipments } from '../hooks'

export default function ShipmentListPage() {
  const [status, setStatus] = useState('')
  const { data, error } = useShipments(status)
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Status
          <select value={status} onChange={e => setStatus(e.target.value)}>
            <option value="">All</option>
            {['BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'AT_CUSTOMS', 'DELIVERED', 'CANCELLED'].map(s => <option key={s}>{s}</option>)}
          </select>
        </label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No shipments.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Route</th><th>Pick up</th><th>Deliver by</th><th className="amount">Weight</th><th className="amount">Freight</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(s => (
              <tr key={s.id}>
                <td><Link to={`/logistics/shipments/${s.id}`}>{s.pickupCity} ({s.pickupCountry}) → {s.deliveryCity} ({s.deliveryCountry})</Link></td>
                <td>{date(s.pickupOn)}</td>
                <td>{date(s.deliverBy)}</td>
                <td className="amount">{s.weightKg.toLocaleString('en-IN')} KG</td>
                <td className="amount">{s.freightMinor === 0 ? 'None' : money(s.freightMinor, s.currency)}</td>
                <td><span className="status">{s.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
