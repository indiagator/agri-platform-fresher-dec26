import { useState } from 'react'
import { Link } from 'react-router-dom'
import { date, money } from '../../../shared/api'
import { useInvoices } from '../hooks'

export default function InvoiceListPage() {
  const [paymentStatus, setPaymentStatus] = useState('')
  const { data, error } = useInvoices(paymentStatus)
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Payment
          <select value={paymentStatus} onChange={e => setPaymentStatus(e.target.value)}>
            <option value="">All</option>
            {['UNPAID', 'PART_PAID', 'PAID'].map(s => <option key={s}>{s}</option>)}
          </select>
        </label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No invoices.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Invoice</th><th>Issued</th><th>Due</th><th className="amount">Total</th><th className="amount">Paid</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(i => (
              <tr key={i.id}>
                <td><Link to={`/billing/invoices/${i.id}`}>{i.invoiceNumber}</Link></td>
                <td>{i.issuedOn ? date(i.issuedOn) : '—'}</td>
                <td>{i.dueOn ? date(i.dueOn) : '—'}</td>
                <td className="amount">{money(i.totalMinor, i.currency)}</td>
                <td className="amount">{money(i.paidMinor, i.currency)}</td>
                <td><span className="status">{i.status}</span> <span className="status">{i.paymentStatus}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
