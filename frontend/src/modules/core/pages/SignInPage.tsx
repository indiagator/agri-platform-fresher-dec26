import { useState } from 'react'
import { NavLink } from 'react-router-dom'
import { useSignIn } from '../hooks'

/** shared/api.ts sends the person here, with ?next=, when a call answers 401. */
export default function SignInPage() {
  const { signIn, error } = useSignIn()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  return (
    <>
      <h2>Sign in</h2>
      <p className="sample-note">Sign-in is not built yet: Group 5 adds it. Until then you are already signed in as the owner of
        Metro Fresh Traders. To act for another company, choose it under <NavLink to="/core/companies">Companies</NavLink>; to be
        another sample person, send the <code>X-Sample-User</code> header (contracts.md, section 7).</p>
      <p>Once sign-in is built: <code>owner.metro@example.com</code>, <code>owner.farm@example.com</code> and the other sample
        people in contracts.md section 7, password <code>sample1234</code>.</p>
      <form onSubmit={e => { e.preventDefault(); void signIn(email, password) }}>
        <label>Email <input type="email" autoComplete="username" value={email} onChange={e => setEmail(e.target.value)} /></label>
        <label>Password <input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} /></label>
        <button>Sign in</button>
      </form>
      {error && <p role="alert">{error}</p>}
    </>
  )
}
