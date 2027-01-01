import { useEffect, useState } from 'react'
import { integrationApi } from './api'
import type { Dashboard, Hit } from './types'

/** Every module's figures for the home page. */
export function useDashboard() {
  const [dashboard, setDashboard] = useState<Dashboard | null>(null)
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    integrationApi.dashboard().then(setDashboard, (e: Error) => setError(e.message))
  }, [])
  return { dashboard, error }
}

/** Searches every module as the person types: waits for a pause, and for at least 2 characters. */
export function useSearch(text: string) {
  const [groups, setGroups] = useState<{ module: string; hits: Hit[] }[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    const q = text.trim()
    if (q.length < 2) { setGroups(null); setError(null); return }
    let current = true
    const timer = setTimeout(() => {
      integrationApi.search(q).then(
        answer => { if (current) { setGroups(answer.groups.filter(g => g.hits.length > 0)); setError(null) } },
        (e: Error) => { if (current) setError(e.message) },
      )
    }, 300)
    return () => { current = false; clearTimeout(timer) }
  }, [text])
  return { groups, error }
}
