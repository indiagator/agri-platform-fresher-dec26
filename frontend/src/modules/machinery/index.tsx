import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import BookingListPage from './pages/BookingListPage'
import BookingPage from './pages/BookingPage'
import MachineListPage from './pages/MachineListPage'
import MachinePage from './pages/MachinePage'

/** Group 6 builds this module: machines for hire and their bookings. */
function Page() {
  return (
    <>
      <h1>Machinery</h1>
      <p className="sample-note">Sample data. Group 6 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Machinery">
        <NavLink to="/machinery/machines">Machines</NavLink>
        <NavLink to="/machinery/bookings">Bookings</NavLink>
      </nav>
      <Routes>
        <Route index element={<MachineListPage />} />
        <Route path="machines" element={<MachineListPage />} />
        <Route path="machines/:id" element={<MachinePage />} />
        <Route path="bookings" element={<BookingListPage />} />
        <Route path="bookings/:id" element={<BookingPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/machinery', label: 'Machinery', Page }
export default module
