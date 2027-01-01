import { useEffect, useState } from 'react'
import { money } from '../../shared/api'
import { manpowerApi, type JobFilters, type WorkerFilters } from './api'
import type { Job } from './types'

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

export const useJobs = (f: JobFilters) =>
  useLoad(() => manpowerApi.jobs(f).then(page => page.items), [f.q, f.country, f.status])

/** A job and the name of the company that posted it. */
export const useJob = (id: string) =>
  useLoad(async () => {
    const job = await manpowerApi.job(id)
    const company = await manpowerApi.company(job.companyId).catch(() => null)
    return { job, companyName: company?.name ?? 'A company' }
  }, [id])

export const useWorkers = (f: WorkerFilters) =>
  useLoad(() => manpowerApi.workers(f).then(page => page.items), [f.skill, f.country])

export const useWorker = (id: string) => useLoad(() => manpowerApi.worker(id), [id])

/** "₹40,000.00 a month" */
export const payText = (job: Job) =>
  `${money(job.payMinor, job.currency)} a ${job.payPer.toLowerCase()}`
