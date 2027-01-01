import { api, query, type Paged } from '../../shared/api'
import type { CompanyName, Product, SellerProfile } from './types'

export interface ProductFilters { q?: string; category?: string; companyId?: string }

/** Catalogue's calls to the backend. Hooks use these; pages never do. */
export const catalogueApi = {
  products: (filters: ProductFilters) => api<Paged<Product>>(`/catalogue/products${query({ ...filters })}`),
  product: (id: string) => api<Product>(`/catalogue/products/${id}`),
  seller: (companyId: string) => api<SellerProfile>(`/catalogue/sellers/${companyId}`),
  /** Core's address, for the seller's name. */
  company: (id: string) => api<CompanyName>(`/core/companies/${id}`),
}
