import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useCompanies } from '../hooks'

export default function CompanyListPage() {
  const [q, setQ] = useState('')
  const { data, error } = useCompanies(q)
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Name <input value={q} onChange={e => setQ(e.target.value)} /></label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No companies found.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Company</th><th>Kinds</th><th>Place</th></tr></thead>
          <tbody>
            {data.map(c => (
              <tr key={c.id}>
                <td><Link to={`/core/companies/${c.id}`}>{c.name}</Link></td>
                <td>{c.kinds.join(', ')}</td>
                <td>{c.city}, {c.country}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
