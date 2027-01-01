import { Link, useParams } from 'react-router-dom'
import { useChosenCompany, useCompany } from '../hooks'

export default function CompanyPage() {
  const { id = '' } = useParams()
  const { data, error } = useCompany(id)
  const { companyId, choose } = useChosenCompany()
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  return (
    <>
      <p><Link to="/core/companies">← All companies</Link></p>
      <h2>{data.name}</h2>
      <dl className="facts">
        <dt>Kinds</dt><dd>{data.kinds.join(', ')}</dd>
        <dt>Place</dt><dd>{data.city}, {data.state}, {data.country} {data.pincode}</dd>
      </dl>
      {companyId === data.id
        ? <p>You are acting for this company.</p>
        : <button onClick={() => choose(data.id)}>Act for this company (sample)</button>}
    </>
  )
}
