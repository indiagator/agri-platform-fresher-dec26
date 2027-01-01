import { Link } from 'react-router-dom'
import { dateTime } from '../../../shared/api'
import { useChosenCompany, useCompanies, useMe, useNotifications } from '../hooks'

/** Who is signed in, the company they act for, and their notifications. */
export default function AccountPage() {
  const me = useMe()
  const companies = useCompanies('')
  const notifications = useNotifications()
  const { companyId, choose } = useChosenCompany()
  return (
    <>
      <h2>Signed in</h2>
      {me.error && <p role="alert">{me.error}</p>}
      {!me.data && !me.error && <p>Loading…</p>}
      {me.data && (
        <dl className="facts">
          <dt>Name</dt><dd>{me.data.user.fullName}</dd>
          <dt>Email</dt><dd>{me.data.user.email}</dd>
          <dt>Platform admin</dt><dd>{me.data.user.platformAdmin ? 'Yes' : 'No'}</dd>
          <dt>Companies</dt>
          <dd>{me.data.companies.length === 0 ? 'None' : me.data.companies.map(c => `${c.companyName} (${c.role})`).join(', ')}</dd>
        </dl>
      )}

      <h2>Acting for</h2>
      {/* Sample: any sample company may be chosen, to play both sides. The real page offers only the person's own companies. */}
      <label>Company
        <select value={companyId ?? ''} onChange={e => choose(e.target.value || null)}>
          <option value="">No company chosen</option>
          {companies.data?.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
      </label>

      <h2>Notifications</h2>
      {notifications.error && <p role="alert">{notifications.error}</p>}
      {!notifications.data && !notifications.error && <p>Loading…</p>}
      {notifications.data?.length === 0 && <p>No notifications.</p>}
      <ul>
        {notifications.data?.map(n => (
          <li key={n.id}>
            <strong>{n.link ? <Link to={n.link}>{n.title}</Link> : n.title}</strong> {n.readAt ? '' : '(new)'}
            <br />{n.body} <small>{dateTime(n.createdAt)}</small>
          </li>
        ))}
      </ul>
    </>
  )
}
