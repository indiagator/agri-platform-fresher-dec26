import { useState } from 'react'
import { Link } from 'react-router-dom'
import { date } from '../../../shared/api'
import { payText, useJobs } from '../hooks'

export default function JobListPage() {
  const [q, setQ] = useState('')
  const [status, setStatus] = useState('')
  const { data, error } = useJobs({ q, status })
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Search <input value={q} onChange={e => setQ(e.target.value)} placeholder="tractor" /></label>
        <label>Status
          <select value={status} onChange={e => setStatus(e.target.value)}>
            <option value="">All</option><option>OPEN</option><option>CLOSED</option>
          </select>
        </label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No jobs match.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Job</th><th>Place</th><th>Dates</th><th className="amount">People</th><th className="amount">Pay</th><th>Status</th></tr></thead>
          <tbody>
            {data.map(j => (
              <tr key={j.id}>
                <td><Link to={`/manpower/jobs/${j.id}`}>{j.title}</Link></td>
                <td>{j.city}, {j.country}</td>
                <td>{date(j.startsOn)} to {date(j.endsOn)}</td>
                <td className="amount">{j.peopleNeeded}</td>
                <td className="amount">{payText(j)}</td>
                <td><span className="status">{j.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
