import { Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import ProductListPage from './pages/ProductListPage'
import ProductPage from './pages/ProductPage'
import SellerPage from './pages/SellerPage'

/** Group 7 builds this module: the products farms offer, and each seller's profile. */
function Page() {
  return (
    <>
      <h1>Catalogue</h1>
      <p className="sample-note">Sample data. Group 7 replaces this with the real module.</p>
      <Routes>
        <Route index element={<ProductListPage />} />
        <Route path="products" element={<ProductListPage />} />
        <Route path="products/:id" element={<ProductPage />} />
        <Route path="sellers/:companyId" element={<SellerPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/catalogue', label: 'Catalogue', Page }
export default module
