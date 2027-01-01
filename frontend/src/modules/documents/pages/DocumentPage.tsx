import { Link, useParams } from 'react-router-dom'
import { useDocument, useDocumentFile } from '../hooks'

export default function DocumentPage() {
  const { id = '' } = useParams()
  const { data: document, error } = useDocument(id)
  const file = useDocumentFile(id, !!document?.fileName)
  if (error) return <p role="alert">{error}</p>
  if (!document) return <p>Loading…</p>
  return (
    <>
      <p><Link to={`/documents?orderId=${document.orderId}`}>← This order's checklist</Link></p>
      <h2>{document.typeName} <span className="status">{document.status}</span></h2>
      <dl className="facts">
        <dt>Code</dt><dd>{document.typeCode}</dd>
        <dt>Order</dt><dd><Link to={`/orders/orders/${document.orderId}`}>Open the order</Link></dd>
        <dt>File</dt>
        <dd>
          {!document.fileName ? 'Not uploaded yet'
            : file.error ? <span role="alert">{document.fileName}: {file.error}</span>
            : !file.data ? `${document.fileName} (getting the file…)`
            : <a href={file.data} download={document.fileName} target="_blank" rel="noreferrer">{document.fileName}</a>}
        </dd>
        {document.reason && <><dt>Why rejected</dt><dd>{document.reason}</dd></>}
      </dl>
      <p><em>Group 1 adds the steps here: upload the file (with upload() from shared/api.ts, to POST /documents/trade-documents/{'{id}'}/file), accept, reject.</em></p>
    </>
  )
}
