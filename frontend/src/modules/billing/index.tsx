import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import InvoiceListPage from './pages/InvoiceListPage'
import InvoicePage from './pages/InvoicePage'
import StatementPage from './pages/StatementPage'

/** Group 8 builds this module: invoices, payments, refunds and statements. */
function Page() {
  return (
    <>
      <h1>Billing</h1>
      <p className="sample-note">Sample data. Group 8 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Billing">
        <NavLink to="/billing" end>Invoices</NavLink>
        <NavLink to="/billing/statement">Statement</NavLink>
      </nav>
      <Routes>
        <Route index element={<InvoiceListPage />} />
        <Route path="invoices" element={<InvoiceListPage />} />
        <Route path="invoices/:id" element={<InvoicePage />} />
        <Route path="statement" element={<StatementPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/billing', label: 'Billing', Page }
export default module
