import type { ShipmentStatus } from '../types'

const STEPS: ShipmentStatus[] = ['BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'AT_CUSTOMS', 'DELIVERED']

/** Where the shipment is now. A shipment may pass IN_TRANSIT twice (before and after customs); this shows the furthest point. */
export default function ShipmentProgress({ status }: { status: ShipmentStatus }) {
  if (status === 'CANCELLED') return <p><span className="status">CANCELLED</span></p>
  const reached = STEPS.indexOf(status)
  return (
    <ol className="steps">
      {STEPS.map((step, i) => <li key={step} className={i < reached ? 'done' : i === reached ? 'current' : ''}>{step.replace('_', ' ')}</li>)}
    </ol>
  )
}
