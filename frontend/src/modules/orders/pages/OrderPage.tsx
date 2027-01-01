import { Link, useParams } from 'react-router-dom'
import { date, dateTime, money } from '../../../shared/api'
import OrderSteps from '../components/OrderSteps'
import { useCompanyNames, useOrder, useOrderRelated } from '../hooks'

/** One order: its steps, its lines, and its papers, shipment and invoice from the other modules. */
export default function OrderPage() {
  const { id = '' } = useParams()
  const { data: order, error } = useOrder(id)
  const related = useOrderRelated(id)
  const companyName = useCompanyNames()
  if (error) return <p role="alert">{error}</p>
  if (!order) return <p>Loading…</p>
  return (
    <>
      <p><Link to="/orders/orders">← All orders</Link></p>
      <h2>{order.orderNumber}</h2>
      <OrderSteps status={order.status} />
      <dl className="facts">
        <dt>Placed</dt><dd>{dateTime(order.createdAt)}</dd>
        <dt>Buyer</dt><dd>{companyName(order.buyerCompanyId)}</dd>
        <dt>Seller</dt><dd>{companyName(order.sellerCompanyId)}</dd>
        <dt>Paid</dt><dd>{order.paidOn ? date(order.paidOn) : 'Not yet'}</dd>
      </dl>

      <h3>Lines</h3>
      <table>
        <thead><tr><th>Product</th><th className="amount">Quantity</th><th className="amount">Price</th><th className="amount">Line total</th></tr></thead>
        <tbody>
          {order.lines.map(l => (
            <tr key={l.productId}>
              <td>{l.productName}</td>
              <td className="amount">{l.quantity.toLocaleString('en-IN')} {l.unit}</td>
              <td className="amount">{money(l.unitPriceMinor, order.currency)}</td>
              <td className="amount">{money(l.lineTotalMinor, order.currency)}</td>
            </tr>
          ))}
          <tr><th colSpan={3}>Total (no tax)</th><th className="amount">{money(order.totalMinor, order.currency)}</th></tr>
        </tbody>
      </table>

      <h3>Papers, shipment and invoice</h3>
      {related.error && <p role="alert">{related.error}</p>}
      {!related.data && !related.error && <p>Loading…</p>}
      {related.data && (
        <ul>
          <li><Link to={`/documents?orderId=${order.id}`}>Trade documents</Link>:{' '}
            {related.data.papers.total === 0 ? 'no checklist yet' : `${related.data.papers.missing} of ${related.data.papers.total} missing`}</li>
          <li>Shipment: {related.data.shipment
            ? <Link to={`/logistics/shipments/${related.data.shipment.id}`}>{related.data.shipment.status}</Link> : 'not booked yet'}</li>
          <li>Invoice: {related.data.invoice
            ? <Link to={`/billing/invoices/${related.data.invoice.id}`}>{related.data.invoice.invoiceNumber}, {related.data.invoice.status}, {related.data.invoice.paymentStatus}</Link>
            : 'not drafted yet'}</li>
        </ul>
      )}
      <p><em>Group 4 adds the steps here: confirm and cancel.</em></p>
    </>
  )
}
