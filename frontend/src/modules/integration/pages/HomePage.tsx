import { Link } from 'react-router-dom'
import { useDashboard } from '../hooks'

/** The home page: every module's figures, each linking to its page. */
export default function HomePage() {
  const { dashboard, error } = useDashboard()
  return (
    <>
      <h1>Agri Platform</h1>
      <p>A bridge between India and farms in Russia: buy what they grow, move it, and find the people and machines it takes.</p>
      <p className="sample-note">Sample data. Integration joins every module's real figures here as the groups merge.</p>
      {error && <p role="alert">{error}</p>}
      {!dashboard && !error && <p>Loading…</p>}
      {dashboard?.groups.length === 0 && <p>Nothing to show yet. Choose a company on the Account page.</p>}
      <div className="cards">
        {dashboard?.groups.map(group => (
          <section key={group.module} className="card">
            <h2><Link to={`/${group.module}`}>{group.module}</Link></h2>
            {group.figures.length === 0 && <p>Nothing here yet.</p>}
            {group.figures.map(figure => (
              <div key={figure.label} className="figure">
                {figure.link ? <Link to={figure.link}>{figure.label}</Link> : <span>{figure.label}</span>}
                <strong>{figure.value}</strong>
              </div>
            ))}
          </section>
        ))}
      </div>
    </>
  )
}
