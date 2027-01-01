import { useState } from 'react'
import { useSignIn } from '../hooks'

/** shared/api.ts sends the person here, with ?next=, when a call answers 401. */
export default function SignInPage() {
  const { signIn, error } = useSignIn()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  return (
    <>
      <h2>Sign in</h2>
      <p>Sample people: <code>owner.metro@example.com</code>, <code>owner.farm@example.com</code> and the others in contracts.md
        section 7, password <code>sample1234</code>.</p>
      <form onSubmit={e => { e.preventDefault(); void signIn(email, password) }}>
        <label>Email <input type="email" autoComplete="username" value={email} onChange={e => setEmail(e.target.value)} /></label>
        <label>Password <input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} /></label>
        <button>Sign in</button>
      </form>
      {error && <p role="alert">{error}</p>}
    </>
  )
}
