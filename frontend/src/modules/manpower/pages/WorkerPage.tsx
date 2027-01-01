import { Link, useParams } from 'react-router-dom'
import { date } from '../../../shared/api'
import { useWorker } from '../hooks'

export default function WorkerPage() {
  const { id = '' } = useParams()
  const { data: w, error } = useWorker(id)
  if (error) return <p role="alert">{error}</p>
  if (!w) return <p>Loading…</p>
  return (
    <>
      <p><Link to="/manpower/workers">← All workers</Link></p>
      <h2>{w.fullName}</h2>
      <dl className="facts">
        <dt>Skills</dt><dd>{w.skills.join(', ')}</dd>
        <dt>Languages</dt><dd>{w.languages.join(', ')}</dd>
        <dt>Lives in</dt><dd>{w.city}, {w.state}, {w.country}</dd>
        <dt>Free</dt><dd>{date(w.availableFrom)} to {date(w.availableTo)}</dd>
      </dl>
    </>
  )
}
