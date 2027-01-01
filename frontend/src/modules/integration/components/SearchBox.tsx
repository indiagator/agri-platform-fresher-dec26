import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useSearch } from '../hooks'

/** The search box in the menu: results from every module, grouped by module. */
export default function SearchBox() {
  const [text, setText] = useState('')
  const { groups, error } = useSearch(text)
  const close = () => setText('')
  return (
    <div className="search" role="search">
      <input type="search" placeholder="Search" aria-label="Search every module" value={text}
             onChange={e => setText(e.target.value)} onKeyDown={e => { if (e.key === 'Escape') close() }} />
      {(groups || error) && (
        <div className="search-results">
          {error && <p role="alert">{error}</p>}
          {groups?.length === 0 && <p>Nothing found.</p>}
          {groups?.map(group => (
            <section key={group.module}>
              <h3>{group.module}</h3>
              <ul>
                {group.hits.map(hit => (
                  <li key={hit.id}>
                    <Link to={hit.link} onClick={close}>{hit.title}</Link>
                    {hit.subtitle && <small>{hit.subtitle}</small>}
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
      )}
    </div>
  )
}
