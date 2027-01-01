import { useDocumentTypes } from '../hooks'

/** The kinds of paper an order may need. CROSS_BORDER ones apply when goods cross a border. */
export default function DocumentTypesPage() {
  const { data, error } = useDocumentTypes()
  if (error) return <p role="alert">{error}</p>
  if (!data) return <p>Loading…</p>
  if (data.length === 0) return <p>No document types.</p>
  return (
    <table>
      <thead><tr><th>Document</th><th>Code</th><th>Needed</th></tr></thead>
      <tbody>
        {data.map(t => <tr key={t.id}><td>{t.name}</td><td><code>{t.code}</code></td><td>{t.appliesWhen}</td></tr>)}
      </tbody>
    </table>
  )
}
