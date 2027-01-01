import { Link, useParams } from 'react-router-dom'
import { date } from '../../../shared/api'
import { payText, useJob } from '../hooks'

export default function JobPage() {
  const { id = '' } = useParams()
  const { data, error } = useJob(id)
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  const { job, companyName } = data
  return (
    <>
      <p><Link to="/manpower/jobs">← All jobs</Link></p>
      <h2>{job.title} <span className="status">{job.status}</span></h2>
      <dl className="facts">
        <dt>Employer</dt><dd>{companyName}</dd>
        <dt>Skill</dt><dd>{job.skill}</dd>
        <dt>Place</dt><dd>{job.city}, {job.state}, {job.country}</dd>
        <dt>Dates</dt><dd>{date(job.startsOn)} to {date(job.endsOn)}</dd>
        <dt>People needed</dt><dd>{job.peopleNeeded}</dd>
        <dt>Pay</dt><dd>{payText(job)} (shown, never invoiced)</dd>
      </dl>
      <p><Link to={`/manpower/workers?skill=${encodeURIComponent(job.skill)}`}>Workers with this skill</Link></p>
      <h3>Deployments</h3>
      <p><em>Group 3 shows here who is deployed on this job (in the sample, Sample Worker 1 on the tractor driver job). Deployments are
        Group 3's own table; its web address comes with their spec.</em></p>
    </>
  )
}
