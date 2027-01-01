import { money } from '../../../shared/api'
import { useStatement } from '../hooks'

/** What the chosen company, as buyer, has been invoiced, has paid, and still owes. */
export default function StatementPage() {
  const { data: s, error } = useStatement()
  if (error) return <p role="alert">{error}</p>
  if (!s) return <p>Loading…</p>
  return (
    <table>
      <tbody>
        <tr><td>Issued invoices</td><td className="amount">{money(s.invoicedMinor, s.currency)}</td></tr>
        <tr><td>− Payments</td><td className="amount">{money(s.paidMinor, s.currency)}</td></tr>
        <tr><td>+ Refunds</td><td className="amount">{money(s.refundedMinor, s.currency)}</td></tr>
        <tr><th>Balance still due</th><th className="amount">{money(s.balanceMinor, s.currency)}</th></tr>
      </tbody>
    </table>
  )
}
