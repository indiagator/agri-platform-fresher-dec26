import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import AccountPage from './pages/AccountPage'
import CompanyListPage from './pages/CompanyListPage'
import CompanyPage from './pages/CompanyPage'
import SignInPage from './pages/SignInPage'

/** Group 5 builds this module: sign-in, the person's account and companies. */
function Page() {
  return (
    <>
      <h1>Account</h1>
      <p className="sample-note">Sample data. Group 5 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Account">
        <NavLink to="/core" end>My account</NavLink>
        <NavLink to="/core/companies">Companies</NavLink>
        <NavLink to="/core/sign-in">Sign in</NavLink>
      </nav>
      <Routes>
        <Route index element={<AccountPage />} />
        <Route path="companies" element={<CompanyListPage />} />
        <Route path="companies/:id" element={<CompanyPage />} />
        <Route path="sign-in" element={<SignInPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/core', label: 'Account', Page }
export default module
