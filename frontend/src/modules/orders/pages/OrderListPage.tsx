import { useState } from 'react'
import { Link } from 'react-router-dom'
import { dateTime, money } from '../../../shared/api'
import StatusFilter from '../components/StatusFilter'
import { useCompanyNames, useOrders } from '../hooks'

export default function OrderListPage() {
  const [status, setStatus] = useState('')
  const { data, error } = useOrders(status)
  const companyName = useCompanyNames()
  return (
    <>
      <StatusFilter value={status} options={['PLACED', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED']} onChange={setStatus} />
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No orders.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Order</th><th>Placed</th><th>Buyer</th><th>Seller</th><th className="amount">Total</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(o => (
              <tr key={o.id}>
                <td><Link to={`/orders/orders/${o.id}`}>{o.orderNumber}</Link></td>
                <td>{dateTime(o.createdAt)}</td>
                <td>{companyName(o.buyerCompanyId)}</td>
                <td>{companyName(o.sellerCompanyId)}</td>
                <td className="amount">{money(o.totalMinor, o.currency)}</td>
                <td><span className="status">{o.status}</span>{o.paidOn && ' PAID'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
