import { useState, type SubmitEvent } from 'react'

type TrackingEvent = {
  status: string
  occurredAt: string
}

type Tracking = {
  shipmentNumber: string
  events: TrackingEvent[]
}

const STATUS_LABELS: Record<string, string> = {
  REGISTERED: 'Registered',
}

function App() {
  const [tracking, setTracking] = useState<Tracking | null>(null)
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)

  async function search(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setTracking(null)
    setError('')
    setPending(true)

    const form = new FormData(event.currentTarget)
    const shipmentNumber = String(form.get('shipmentNumber')).trim()
    const zip = String(form.get('zip')).trim()
    const url = `/api/v1/tracking/shipments/${encodeURIComponent(shipmentNumber)}?zip=${encodeURIComponent(zip)}`

    try {
      const response = await fetch(url)
      if (response.ok) {
        setTracking(await response.json())
        return
      }
      setError(response.status === 404
        ? 'No shipment found for this number and postcode.'
        : `Request failed with status ${response.status}.`)
    } catch {
      setError('The service is not reachable.')
    } finally {
      setPending(false)
    }
  }

  return (
    <main className="card">
      <h1>Track your shipment</h1>
      <p className="hint">Enter the shipment number and the postcode of the delivery address.</p>

      <form onSubmit={search}>
        <label>
          Shipment number
          <input name="shipmentNumber" required placeholder="NP0000000001" />
        </label>
        <label>
          Postcode
          <input name="zip" required inputMode="numeric" pattern="[0-9]{5}" placeholder="89073" />
        </label>
        <button type="submit" disabled={pending}>
          {pending ? 'Searching…' : 'Search'}
        </button>
      </form>

      {error && <p className="error" role="alert">{error}</p>}

      {tracking && (
        <section className="result">
          <h2>{tracking.shipmentNumber}</h2>
          <ol className="timeline">
            {tracking.events.map((trackingEvent) => (
              <li key={trackingEvent.occurredAt + trackingEvent.status}>
                <strong>{STATUS_LABELS[trackingEvent.status] ?? trackingEvent.status}</strong>
                <time dateTime={new Date(trackingEvent.occurredAt).toISOString()}>
                  {new Date(trackingEvent.occurredAt).toLocaleString()}
                </time>
              </li>
            ))}
          </ol>
        </section>
      )}
    </main>
  )
}

export default App
