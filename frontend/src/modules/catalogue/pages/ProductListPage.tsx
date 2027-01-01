import { useState } from 'react'
import { Link } from 'react-router-dom'
import { money } from '../../../shared/api'
import { useProducts } from '../hooks'

/** Products on offer, with a text search and a category filter. */
export default function ProductListPage() {
  const [q, setQ] = useState('')
  const [category, setCategory] = useState('')
  const { data, error } = useProducts({ q, category })
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Search <input value={q} onChange={e => setQ(e.target.value)} placeholder="peas" /></label>
        <label>Category <input value={category} onChange={e => setCategory(e.target.value)} placeholder="Pulses" /></label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No products match.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Product</th><th>Category</th><th>Grade</th><th className="amount">Available</th><th className="amount">Price</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(p => (
              <tr key={p.id}>
                <td><Link to={`/catalogue/products/${p.id}`}>{p.name}</Link></td>
                <td>{p.category}</td>
                <td>{p.grade}</td>
                <td className="amount">{p.quantityAvailable.toLocaleString('en-IN')} {p.unit}</td>
                <td className="amount">{money(p.priceMinor, p.currency)} / {p.unit}</td>
                <td><span className="status">{p.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
