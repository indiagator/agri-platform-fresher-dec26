/** The shapes Catalogue's web addresses answer (docs/contracts.md, sections 3.2 and 6). */

export type Unit = 'KG' | 'TONNE' | 'LITRE' | 'PIECE' | 'BAG'

/** ProductView */
export interface Product {
  id: string; companyId: string; name: string; category: string; grade: string; unit: Unit
  quantityAvailable: number; priceMinor: number; currency: string; status: 'ACTIVE' | 'HIDDEN'
}

/** GET /catalogue/sellers/{companyId}. `regionsServed` is a list of texts (docs/contracts.md, section 6). */
export interface SellerProfile { companyId: string; about: string; regionsServed: string[] }

/** The part of Core's CompanyView this module shows. */
export interface CompanyName { id: string; name: string }
