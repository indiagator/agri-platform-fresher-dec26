import type { OrderStatus } from '../types'

const STEPS: OrderStatus[] = ['PLACED', 'CONFIRMED', 'SHIPPED', 'DELIVERED']

/** Where the order is in its life: the steps done, the current one, and the ones still to come. */
export default function OrderSteps({ status }: { status: OrderStatus }) {
  if (status === 'CANCELLED') return <p><span className="status">CANCELLED</span></p>
  const reached = STEPS.indexOf(status)
  return (
    <ol className="steps">
      {STEPS.map((step, i) => (
        <li key={step} className={i < reached ? 'done' : i === reached ? 'current' : ''}>{step}</li>
      ))}
    </ol>
  )
}
