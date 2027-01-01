import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import EnquiryListPage from './pages/EnquiryListPage'
import EnquiryPage from './pages/EnquiryPage'
import OrderListPage from './pages/OrderListPage'
import OrderPage from './pages/OrderPage'

/** Group 4 builds this module: enquiries, quotes and orders. */
function Page() {
  return (
    <>
      <h1>Orders</h1>
      <p className="sample-note">Sample data. Group 4 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Orders">
        <NavLink to="/orders/orders">Orders</NavLink>
        <NavLink to="/orders/enquiries">Enquiries</NavLink>
      </nav>
      <Routes>
        <Route index element={<OrderListPage />} />
        <Route path="orders" element={<OrderListPage />} />
        <Route path="orders/:id" element={<OrderPage />} />
        <Route path="enquiries" element={<EnquiryListPage />} />
        <Route path="enquiries/:id" element={<EnquiryPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/orders', label: 'Orders', Page }
export default module
