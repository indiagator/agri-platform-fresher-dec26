import { useEffect, useState } from 'react'
import { catalogueApi, type ProductFilters } from './api'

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

export const useProducts = (filters: ProductFilters) =>
  useLoad(() => catalogueApi.products(filters).then(page => page.items), [filters.q, filters.category, filters.companyId])

export const useProduct = (id: string) => useLoad(() => catalogueApi.product(id), [id])

/** A seller's profile and name together, for the product page and the seller page. */
export const useSeller = (companyId: string | undefined) =>
  useLoad(async () => {
    if (!companyId) return undefined
    const [profile, company] = await Promise.all([catalogueApi.seller(companyId), catalogueApi.company(companyId)])
    const regions = Array.isArray(profile.regionsServed) ? profile.regionsServed.join(', ') : profile.regionsServed
    return { name: company.name, about: profile.about, regions }
  }, [companyId])
