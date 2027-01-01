import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { session } from '../../shared/api'
import { coreApi } from './api'

/** What a page gets from a loading hook: nothing yet (loading), the data, or an error message. */
export interface Loaded<T> { data?: T; error?: string }

/** Calls `load` when the page opens and again when any of `inputs` changes; an older answer never overwrites a newer one. */
function useLoad<T>(load: () => Promise<T>, inputs: unknown[]): Loaded<T> {
  const [state, setState] = useState<Loaded<T>>({})
  useEffect(() => {
    let current = true
    setState({})
    load().then(
      data => { if (current) setState({ data }) },
      (e: Error) => { if (current) setState({ error: e.message }) },
    )
    return () => { current = false }
  }, inputs)
  return state
}

export const useMe = () => useLoad(coreApi.me, [])

export const useNotifications = () => useLoad(() => coreApi.notifications().then(page => page.items), [])

export const useCompanies = (q: string) => useLoad(() => coreApi.companies(q).then(page => page.items), [q])

export const useCompany = (id: string) => useLoad(() => coreApi.company(id), [id])

/** The company the person acts for. Every call then sends it as X-Company-Id (shared/api.ts). */
export function useChosenCompany() {
  const [companyId, setCompanyId] = useState(session.companyId())
  const choose = (id: string | null) => { session.chooseCompany(id); setCompanyId(id) }
  return { companyId, choose }
}

/** Signs in, then goes back to the page that asked for it (?next=). */
export function useSignIn() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const [error, setError] = useState<string | null>(null)
  const signIn = async (email: string, password: string) => {
    try {
      const answer = await coreApi.login(email, password)
      session.signedIn(answer.token, answer.companies.map(c => c.companyId))
      navigate(params.get('next') ?? '/core')
    } catch (e) {
      setError((e as Error).message)
    }
  }
  return { signIn, error }
}
