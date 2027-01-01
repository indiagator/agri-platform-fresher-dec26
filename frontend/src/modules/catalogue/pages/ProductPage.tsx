import { Link, useParams } from 'react-router-dom'
import { money } from '../../../shared/api'
import { useProduct, useSeller } from '../hooks'

export default function ProductPage() {
  const { id = '' } = useParams()
  const product = useProduct(id)
  const seller = useSeller(product.data?.companyId)
  if (product.error) return <p role="alert">{product.error}</p>
  if (!product.data) return <p>Loading…</p>
  const p = product.data
  return (
    <>
      <p><Link to="/catalogue">← All products</Link></p>
      <h2>{p.name} <span className="status">{p.status}</span></h2>
      <dl className="facts">
        <dt>Category</dt><dd>{p.category}, grade {p.grade}</dd>
        <dt>Price</dt><dd>{money(p.priceMinor, p.currency)} per {p.unit}</dd>
        <dt>Available</dt><dd>{p.quantityAvailable.toLocaleString('en-IN')} {p.unit}</dd>
        <dt>Seller</dt>
        <dd>{seller.data ? <Link to={`/catalogue/sellers/${p.companyId}`}>{seller.data.name}</Link> : seller.error ?? 'Loading…'}</dd>
      </dl>
      <p><em>Group 7 adds "Ask for a price" here: it sends <code>POST /orders/enquiries</code>.</em></p>
    </>
  )
}
