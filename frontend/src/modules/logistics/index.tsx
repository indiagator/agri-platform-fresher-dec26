import { Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import ShipmentListPage from './pages/ShipmentListPage'
import ShipmentPage from './pages/ShipmentPage'

/** Group 2 builds this module: shipments, their steps and freight. */
function Page() {
  return (
    <>
      <h1>Logistics</h1>
      <p className="sample-note">Sample data. Group 2 replaces this with the real module.</p>
      <Routes>
        <Route index element={<ShipmentListPage />} />
        <Route path="shipments" element={<ShipmentListPage />} />
        <Route path="shipments/:id" element={<ShipmentPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/logistics', label: 'Logistics', Page }
export default module
