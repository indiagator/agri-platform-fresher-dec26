import { useState } from 'react'
import { Link } from 'react-router-dom'
import { money } from '../../../shared/api'
import { useMachines } from '../hooks'

export default function MachineListPage() {
  const [q, setQ] = useState('')
  const { data, error } = useMachines({ q })
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Search <input value={q} onChange={e => setQ(e.target.value)} placeholder="tractor" /></label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No machines match.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Machine</th><th>Type</th><th>Condition</th><th>Place</th><th className="amount">Per day</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(m => (
              <tr key={m.id}>
                <td><Link to={`/machinery/machines/${m.id}`}>{m.name}</Link></td>
                <td>{m.type}</td>
                <td>{m.condition}</td>
                <td>{m.city}, {m.country}</td>
                <td className="amount">{money(m.pricePerDayMinor, m.currency)}</td>
                <td><span className="status">{m.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
