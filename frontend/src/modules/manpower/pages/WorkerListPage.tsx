import { Link, useSearchParams } from 'react-router-dom'
import { date } from '../../../shared/api'
import { useWorkers } from '../hooks'

export default function WorkerListPage() {
  const [params, setParams] = useSearchParams()
  const skill = params.get('skill') ?? ''
  const { data, error } = useWorkers({ skill })
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Skill <input value={skill} onChange={e => setParams(e.target.value ? { skill: e.target.value } : {})} placeholder="Harvesting" /></label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data?.length === 0 && <p>No workers match.</p>}
      {data && data.length > 0 && (
        <table>
          <thead><tr><th>Worker</th><th>Skills</th><th>Languages</th><th>Lives in</th><th>Free</th></tr></thead>
          <tbody>
            {data.map(w => (
              <tr key={w.id}>
                <td><Link to={`/manpower/workers/${w.id}`}>{w.fullName}</Link></td>
                <td>{w.skills.join(', ')}</td>
                <td>{w.languages.join(', ')}</td>
                <td>{w.city}, {w.country}</td>
                <td>{date(w.availableFrom)} to {date(w.availableTo)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
