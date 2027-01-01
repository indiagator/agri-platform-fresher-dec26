import { NavLink, Route, Routes } from 'react-router-dom'
import type { AppModule } from '../../shared/module'
import ChecklistPage from './pages/ChecklistPage'
import DocumentPage from './pages/DocumentPage'
import DocumentTypesPage from './pages/DocumentTypesPage'

/** Group 1 builds this module: each order's trade documents and their checks. */
function Page() {
  return (
    <>
      <h1>Documents</h1>
      <p className="sample-note">Sample data. Group 1 replaces this with the real module.</p>
      <nav className="subnav" aria-label="Documents">
        <NavLink to="/documents" end>Checklists</NavLink>
        <NavLink to="/documents/document-types">Document types</NavLink>
      </nav>
      <Routes>
        <Route index element={<ChecklistPage />} />
        <Route path="trade-documents" element={<ChecklistPage />} />
        <Route path="trade-documents/:id" element={<DocumentPage />} />
        <Route path="document-types" element={<DocumentTypesPage />} />
      </Routes>
    </>
  )
}

const module: AppModule = { path: '/documents', label: 'Documents', Page }
export default module
