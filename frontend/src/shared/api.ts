/**
 * Every call to the backend goes through here, so sign-in and errors are handled once (docs/contracts.md, section 5).
 * It adds the token and the chosen company (X-Company-Id) to every call, and a 401 opens the sign-in page.
 * Pages never do this themselves. Shared file: changed only by Integration.
 */
export class ApiError extends Error {
  constructor(readonly status: number, readonly error: string, message: string) { super(message) }
}

export interface Paged<T> { items: T[]; page: number; size: number; total: number }

/** Group 5 builds this page in the core module. */
export const SIGN_IN_PAGE = '/core/sign-in'

const TOKEN_KEY = 'agri-platform.token'
const COMPANY_KEY = 'agri-platform.company'

/** The calls that answer 401 for a wrong password: they never send the person to the sign-in page. */
const SIGN_IN_CALLS = ['/core/login', '/core/register']

export const session = {
  token: (): string | null => localStorage.getItem(TOKEN_KEY),
  companyId: (): string | null => localStorage.getItem(COMPANY_KEY),

  /**
   * After a successful POST /core/login. Keeps the chosen company if the person still belongs to it; with exactly one
   * company, chooses it; otherwise leaves the choice to the person.
   */
  signedIn(token: string, companyIds: string[]) {
    localStorage.setItem(TOKEN_KEY, token)
    const chosen = localStorage.getItem(COMPANY_KEY)
    if (chosen && companyIds.includes(chosen)) return
    if (companyIds.length === 1) localStorage.setItem(COMPANY_KEY, companyIds[0])
    else localStorage.removeItem(COMPANY_KEY)
  },

  chooseCompany(companyId: string | null) {
    if (companyId) localStorage.setItem(COMPANY_KEY, companyId)
    else localStorage.removeItem(COMPANY_KEY)
  },

  signOut() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(COMPANY_KEY)
  },
}

/** Sends the person to sign in, and back to this page afterwards. */
function toSignIn() {
  session.signOut()
  if (window.location.pathname.startsWith(SIGN_IN_PAGE)) return
  const back = window.location.pathname + window.location.search
  window.location.assign(`${SIGN_IN_PAGE}?next=${encodeURIComponent(back)}`)
}

/** The headers every call carries. */
function headers(withBody: boolean): Record<string, string> {
  const h: Record<string, string> = {}
  if (withBody) h['Content-Type'] = 'application/json'
  const token = session.token()
  if (token) h['Authorization'] = `Bearer ${token}`
  const company = session.companyId()
  if (company) h['X-Company-Id'] = company
  return h
}

export async function api<T>(path: string, init: { method?: string; body?: unknown } = {}): Promise<T> {
  const response = await fetch(`/api/v1${path}`, {
    method: init.method ?? 'GET',
    headers: headers(init.body !== undefined),
    body: init.body === undefined ? undefined : JSON.stringify(init.body),
  })
  if (response.status === 204) return undefined as T
  if (!response.ok) throw await failure(response, path)
  return (await response.json().catch(() => null)) as T
}

/** Turns a failed answer into an ApiError; a 401 opens the sign-in page (except for login and register). */
async function failure(response: Response, path: string): Promise<ApiError> {
  const data = await response.json().catch(() => null)
  if (response.status === 401 && !SIGN_IN_CALLS.includes(path)) toSignIn()
  return new ApiError(response.status, data?.error ?? 'UNKNOWN', data?.message ?? 'Something went wrong. Try again.')
}

/** The largest file the backend takes (docs/contracts.md, section 4). */
export const MAX_FILE_BYTES = 5 * 1024 * 1024

/** The file types the backend takes (docs/contracts.md, section 4); for `<input type="file" accept=...>`. */
export const FILE_TYPES = ['application/pdf', 'image/png', 'image/jpeg']

/**
 * Sends one file to a module's file address, such as upload('/documents/trade-documents/{id}/file', file), as
 * multipart/form-data in a part called `file` (docs/contracts.md, section 4), with the token and the chosen company.
 * Answers the backend's JSON answer. A file over 5 MB or of another type is refused here, with the backend's own codes
 * (400 FILE_TOO_LARGE or FILE_TYPE), before it is sent.
 */
export async function upload<T>(path: string, file: File): Promise<T> {
  if (file.size > MAX_FILE_BYTES) throw new ApiError(400, 'FILE_TOO_LARGE', 'At most 5 MB')
  if (!FILE_TYPES.includes(file.type)) throw new ApiError(400, 'FILE_TYPE', 'Only PDF, PNG and JPEG files')
  const body = new FormData()
  body.append('file', file)
  // No Content-Type here: the browser sets multipart/form-data with its boundary.
  const response = await fetch(`/api/v1${path}`, { method: 'POST', headers: headers(false), body })
  if (!response.ok) throw await failure(response, path)
  if (response.status === 204) return undefined as T
  return (await response.json()) as T
}

/**
 * Fetches a file from a module's file address, such as download('/documents/trade-documents/{id}/file'), with the token and
 * the chosen company. A plain link cannot carry the token, so files are always fetched through here.
 */
export async function download(path: string): Promise<Blob> {
  const response = await fetch(`/api/v1${path}`, { headers: headers(false) })
  if (!response.ok) throw await failure(response, path)
  return response.blob()
}

/**
 * A file as an address for `<img src>` or a link's `href` (download(), then URL.createObjectURL). The caller frees it with
 * URL.revokeObjectURL when the page no longer shows it, usually in the cleanup of the useEffect that asked for it.
 */
export async function objectUrl(path: string): Promise<string> {
  return URL.createObjectURL(await download(path))
}

/** Paise to rupees (or kopecks to roubles), for display only. */
export const money = (minor: number, currency = 'INR') =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(minor / 100)

/** A moment from the backend (UTC), shown in India time: "28 Dec 2026, 11:00 am". */
export const dateTime = (iso: string) =>
  new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short', timeZone: 'Asia/Kolkata' }).format(new Date(iso))

/** A date with no time ("2026-12-28"), shown as "28 Dec 2026" on any computer's clock. */
export const date = (day: string) =>
  new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeZone: 'UTC' }).format(new Date(`${day}T00:00:00Z`))

/** Filters for a list address: query({ q: 'peas', status: '' }) is "?q=peas". Empty values are left out. */
export function query(filters: Record<string, string | undefined | null>): string {
  const params = new URLSearchParams()
  for (const [name, value] of Object.entries(filters)) if (value) params.set(name, value)
  const text = params.toString()
  return text ? `?${text}` : ''
}
