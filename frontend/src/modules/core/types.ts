/** The shapes Core's web addresses answer (docs/contracts.md, sections 3.1, 5 and 6). */

export type Role = 'VIEWER' | 'STAFF' | 'OWNER'

export type CompanyKind = 'BUYER' | 'SELLER' | 'FARM' | 'MACHINE_OWNER'

/** GET /core/me; POST /core/login answers the same plus `token`. */
export interface Me {
  user: { id: string; fullName: string; email: string; platformAdmin: boolean }
  companies: { companyId: string; companyName: string; role: Role }[]
}

export interface SignedIn extends Me { token: string }

/** CompanyView */
export interface Company {
  id: string; name: string; kinds: CompanyKind[]; city: string; state: string; country: string; pincode: string
}

export interface Notification {
  id: string; title: string; body: string; link: string | null; readAt: string | null; createdAt: string
}
