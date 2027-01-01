import { Link, useParams } from 'react-router-dom'
import { date, dateTime, money } from '../../../shared/api'
import ShipmentProgress from '../components/ShipmentProgress'
import { useShipment } from '../hooks'

/** One shipment: where it is, its freight charge, and every step so far. */
export default function ShipmentPage() {
  const { id = '' } = useParams()
  const { data, error } = useShipment(id)
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  const { shipment: s, steps, orderNumber } = data
  return (
    <>
      <p><Link to="/logistics">← All shipments</Link></p>
      <h2>{s.pickupCity} ({s.pickupCountry}) → {s.deliveryCity} ({s.deliveryCountry})</h2>
      <ShipmentProgress status={s.status} />
      <dl className="facts">
        <dt>Order</dt><dd><Link to={`/orders/orders/${s.orderId}`}>{orderNumber}</Link></dd>
        <dt>Pick up</dt><dd>{date(s.pickupOn)}</dd>
        <dt>Deliver by</dt><dd>{date(s.deliverBy)}</dd>
        <dt>Weight</dt><dd>{s.weightKg.toLocaleString('en-IN')} KG</dd>
        <dt>Freight</dt><dd>{s.freightMinor === 0 ? 'No charge' : `${money(s.freightMinor, s.currency)}, added to the order's invoice`}</dd>
      </dl>

      <h3>Steps</h3>
      {steps.length === 0 && <p>No steps yet.</p>}
      <table>
        <thead><tr><th>When</th><th>Step</th><th>Place</th><th>Note</th></tr></thead>
        <tbody>
          {steps.map((step, i) => (
            <tr key={i}><td>{dateTime(step.happenedAt)}</td><td>{step.status}</td><td>{step.place ?? '—'}</td><td>{step.note ?? ''}</td></tr>
          ))}
        </tbody>
      </table>
      <p><em>Group 2 adds the steps here (POST /logistics/shipments/{'{id}'}/steps), and its own carriers and freight rates.</em></p>
    </>
  )
}
