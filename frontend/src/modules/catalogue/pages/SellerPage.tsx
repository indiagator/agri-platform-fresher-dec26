import { Link, useParams } from 'react-router-dom'
import { money } from '../../../shared/api'
import { useProducts, useSeller } from '../hooks'

/** A seller's profile and the products they offer. */
export default function SellerPage() {
  const { companyId = '' } = useParams()
  const seller = useSeller(companyId)
  const products = useProducts({ companyId })
  if (seller.error) return <p role="alert">{seller.error}</p>
  if (!seller.data) return <p>Loading…</p>
  return (
    <>
      <p><Link to="/catalogue">← All products</Link></p>
      <h2>{seller.data.name}</h2>
      <p>{seller.data.about}</p>
      <dl className="facts"><dt>Serves</dt><dd>{seller.data.regions}</dd></dl>
      <h3>Products</h3>
      {products.error && <p role="alert">{products.error}</p>}
      {products.data?.length === 0 && <p>No products on offer.</p>}
      <ul>
        {products.data?.map(p => (
          <li key={p.id}><Link to={`/catalogue/products/${p.id}`}>{p.name}</Link>: {money(p.priceMinor, p.currency)} per {p.unit}</li>
        ))}
      </ul>
    </>
  )
}
