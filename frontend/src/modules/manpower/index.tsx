import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import JobListPage from './pages/JobListPage'
import JobPage from './pages/JobPage'
import WorkerListPage from './pages/WorkerListPage'
import WorkerPage from './pages/WorkerPage'

/** Group 3 builds this module: farm jobs, workers' profiles and deployments. */
function Page() {
  return (
    <>
      <h1>Manpower</h1>
      <p className="sample-note">Sample data. Group 3 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Manpower">
        <NavLink to="/manpower/jobs">Jobs</NavLink>
        <NavLink to="/manpower/workers">Workers</NavLink>
      </nav>
      <Routes>
        <Route index element={<JobListPage />} />
        <Route path="jobs" element={<JobListPage />} />
        <Route path="jobs/:id" element={<JobPage />} />
        <Route path="workers" element={<WorkerListPage />} />
        <Route path="workers/:id" element={<WorkerPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/manpower', label: 'Manpower', Page }
export default module
