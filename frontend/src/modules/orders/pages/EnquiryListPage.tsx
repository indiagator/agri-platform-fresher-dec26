import { useState } from 'react'
import { Link } from 'react-router-dom'
import { dateTime } from '../../../shared/api'
import StatusFilter from '../components/StatusFilter'
import { useCompanyNames, useEnquiries } from '../hooks'

export default function EnquiryListPage() {
  const [status, setStatus] = useState('')
  const { data, error } = useEnquiries(status)
  const companyName = useCompanyNames()
  return (
    <>
      <StatusFilter value={status} options={['OPEN', 'QUOTED', 'CLOSED']} onChange={setStatus} />
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No enquiries.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Product</th><th className="amount">Quantity</th><th>Buyer</th><th>Asked</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(e => (
              <tr key={e.id}>
                <td><Link to={`/orders/enquiries/${e.id}`}>{e.productName}</Link></td>
                <td className="amount">{e.quantity.toLocaleString('en-IN')} {e.unit}</td>
                <td>{companyName(e.buyerCompanyId)}</td>
                <td>{dateTime(e.createdAt)}</td>
                <td><span className="status">{e.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
