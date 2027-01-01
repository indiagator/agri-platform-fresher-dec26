import { Link, useSearchParams } from 'react-router-dom'
import { progress, useDocuments, useOrders } from '../hooks'

/** An order's trade documents: which are missing, uploaded, accepted or rejected. */
export default function ChecklistPage() {
  const [params, setParams] = useSearchParams()
  const orderId = params.get('orderId') ?? ''
  const status = params.get('status') ?? ''
  const setFilter = (name: string, value: string) => {
    const next = new URLSearchParams(params)
    if (value) next.set(name, value); else next.delete(name)
    setParams(next)
  }
  const orders = useOrders()
  const { data, error } = useDocuments(orderId, status)
  const orderNumber = (id: string) => orders.data?.find(o => o.id === id)?.orderNumber ?? id
  const { accepted, open } = progress(data ?? [])
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Order
          <select value={orderId} onChange={e => setFilter('orderId', e.target.value)}>
            <option value="">All orders</option>
            {orders.data?.map(o => <option key={o.id} value={o.id}>{o.orderNumber} ({o.status})</option>)}
          </select>
        </label>
        <label>Status
          <select value={status} onChange={e => setFilter('status', e.target.value)}>
            <option value="">All</option>
            {['MISSING', 'UPLOADED', 'ACCEPTED', 'REJECTED'].map(s => <option key={s}>{s}</option>)}
          </select>
        </label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No documents. An order gets its checklist when it is confirmed.</p>}
      {data && data.length > 0 && (
        <>
          <p>{accepted} accepted, {open} still to do.</p>
          <table>
            <thead><tr><th>Order</th><th>Document</th><th>File</th><th>Status</th></tr></thead>
            <tbody>
              {data.map(d => (
                <tr key={d.id}>
                  <td><Link to={`/orders/orders/${d.orderId}`}>{orderNumber(d.orderId)}</Link></td>
                  <td><Link to={`/documents/trade-documents/${d.id}`}>{d.typeName}</Link></td>
                  <td>{d.fileName ?? '—'}</td>
                  <td><span className="status">{d.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}
    </>
  )
}
