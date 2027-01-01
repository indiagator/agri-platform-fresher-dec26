/** A drop-down of statuses; the empty choice means all of them. */
export default function StatusFilter({ value, options, onChange }: { value: string; options: string[]; onChange: (status: string) => void }) {
  return (
    <form className="filters" onSubmit={e => e.preventDefault()}>
      <label>Status
        <select value={value} onChange={e => onChange(e.target.value)}>
          <option value="">All</option>
          {options.map(o => <option key={o}>{o}</option>)}
        </select>
      </label>
    </form>
  )
}
