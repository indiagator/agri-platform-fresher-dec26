import { Link, useParams } from 'react-router-dom'
import { dateTime } from '../../../shared/api'
import { useCompanyNames, useEnquiry } from '../hooks'

export default function EnquiryPage() {
  const { id = '' } = useParams()
  const { data: enquiry, error } = useEnquiry(id)
  const companyName = useCompanyNames()
  if (error) return <p role="alert">{error}</p>
  if (!enquiry) return <p>Loading…</p>
  return (
    <>
      <p><Link to="/orders/enquiries">← All enquiries</Link></p>
      <h2>{enquiry.quantity.toLocaleString('en-IN')} {enquiry.unit} of {enquiry.productName} <span className="status">{enquiry.status}</span></h2>
      <dl className="facts">
        <dt>Product</dt><dd><Link to={`/catalogue/products/${enquiry.productId}`}>{enquiry.productName}</Link></dd>
        <dt>Buyer</dt><dd>{companyName(enquiry.buyerCompanyId)}</dd>
        <dt>Seller</dt><dd>{companyName(enquiry.sellerCompanyId)}</dd>
        <dt>Asked</dt><dd>{dateTime(enquiry.createdAt)}</dd>
        <dt>Message</dt><dd>{enquiry.message ?? '—'}</dd>
      </dl>
      <p><em>Group 4 adds the quotes here: send a quote, accept or decline it. The contract has no address to list quotes yet.</em></p>
    </>
  )
}
