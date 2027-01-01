import { useState } from 'react'
import BookingTable from '../components/BookingTable'
import { useBookings, useCompanyNames } from '../hooks'

export default function BookingListPage() {
  const [status, setStatus] = useState('')
  const { data, error } = useBookings({ status })
  const companyName = useCompanyNames()
  return (
    <>
      <form className="filters" onSubmit={e => e.preventDefault()}>
        <label>Status
          <select value={status} onChange={e => setStatus(e.target.value)}>
            <option value="">All</option>
            {['REQUESTED', 'ACCEPTED', 'DECLINED', 'CANCELLED'].map(s => <option key={s}>{s}</option>)}
          </select>
        </label>
      </form>
      {error && <p role="alert">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data && <BookingTable bookings={data} renterName={companyName} />}
    </>
  )
}
