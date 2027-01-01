import { Link, useParams } from 'react-router-dom'
import { date, money } from '../../../shared/api'
import { useInvoice } from '../hooks'

/** One invoice: goods and freight lines, tax on the subtotal, payments, and what is still due. */
export default function InvoicePage() {
  const { id = '' } = useParams()
  const { data, error } = useInvoice(id)
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  const { invoice: inv, dueMinor } = data
  const m = (minor: number) => money(minor, inv.currency)
  return (
    <>
      <p><Link to="/billing">← All invoices</Link></p>
      <h2>{inv.invoiceNumber} <span className="status">{inv.status}</span> <span className="status">{inv.paymentStatus}</span></h2>
      <dl className="facts">
        <dt>Order</dt><dd><Link to={`/orders/orders/${inv.orderId}`}>Open the order</Link></dd>
        <dt>Issued</dt><dd>{inv.issuedOn ? date(inv.issuedOn) : 'Not yet (draft)'}</dd>
        <dt>Due</dt><dd>{inv.dueOn ? date(inv.dueOn) : '—'}</dd>
      </dl>

      <h3>Lines</h3>
      <table>
        <thead><tr><th>Description</th><th className="amount">Quantity</th><th className="amount">Price</th><th className="amount">Amount</th></tr></thead>
        <tbody>
          {inv.lines.map((l, i) => (
            <tr key={i}>
              <td>{l.description}</td>
              <td className="amount">{l.quantity.toLocaleString('en-IN')} {l.unit}</td>
              <td className="amount">{m(l.unitPriceMinor)}</td>
              <td className="amount">{m(l.lineTotalMinor)}</td>
            </tr>
          ))}
          <tr><td colSpan={3}>Subtotal</td><td className="amount">{m(inv.subtotalMinor)}</td></tr>
          <tr><td colSpan={3}>Tax at {inv.taxPercent}%</td><td className="amount">{m(inv.taxMinor)}</td></tr>
          <tr><th colSpan={3}>Total</th><th className="amount">{m(inv.totalMinor)}</th></tr>
          <tr><td colSpan={3}>Paid (payments less refunds)</td><td className="amount">{m(inv.paidMinor)}</td></tr>
          <tr><th colSpan={3}>Still due</th><th className="amount">{m(dueMinor)}</th></tr>
        </tbody>
      </table>

      <h3>Payments</h3>
      {inv.payments.length === 0 && <p>No payments yet.</p>}
      {inv.payments.length > 0 && (
        <table>
          <thead><tr><th>Paid on</th><th>Method</th><th>Reference</th><th className="amount">Amount</th></tr></thead>
          <tbody>
            {inv.payments.map(p => (
              <tr key={p.id}><td>{date(p.paidOn)}</td><td>{p.method}</td><td>{p.reference ?? '—'}</td><td className="amount">{money(p.amountMinor, p.currency)}</td></tr>
            ))}
          </tbody>
        </table>
      )}
      <p><em>Group 8 adds the steps here: issue the invoice, record a payment, refunds.</em></p>
    </>
  )
}
