import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, getAuth } from '../api'
import './seats.css'

const MAX_SEATS = 6

export default function SeatPicker() {
  const { showId } = useParams()
  const navigate = useNavigate()

  const [show, setShow] = useState(null)
  const [seats, setSeats] = useState([])
  const [selected, setSelected] = useState([])
  const [booking, setBooking] = useState(null)
  const [secondsLeft, setSecondsLeft] = useState(0)
  const [message, setMessage] = useState({ type: '', text: '' })
  const [busy, setBusy] = useState(false)

  const loadSeats = useCallback(async () => {
    const data = await api(`/api/shows/${showId}/seats`)
    setSeats(data)
  }, [showId])

  useEffect(() => {
    api('/api/shows')
      .then((list) => setShow(list.find((s) => String(s.id) === showId) || null))
      .catch(() => {})
    loadSeats().catch((err) => setMessage({ type: 'error', text: err.message }))
  }, [showId, loadSeats])

  // Countdown for the 5 minute hold
  useEffect(() => {
    if (!booking) return
    const tick = () => {
      const left = Math.max(
        0,
        Math.round((new Date(booking.holdExpiresAt) - Date.now()) / 1000),
      )
      setSecondsLeft(left)
      if (left === 0) {
        setBooking(null)
        setMessage({ type: 'error', text: 'Your hold expired. Please pick your seats again.' })
        loadSeats().catch(() => {})
      }
    }
    tick()
    const timer = setInterval(tick, 1000)
    return () => clearInterval(timer)
  }, [booking, loadSeats])

  function toggle(seat) {
    if (booking || seat.status !== 'AVAILABLE') return
    setSelected((current) => {
      if (current.includes(seat.showSeatId)) {
        return current.filter((id) => id !== seat.showSeatId)
      }
      return current.length >= MAX_SEATS ? current : [...current, seat.showSeatId]
    })
  }

  async function hold() {
    if (!getAuth()) {
      navigate('/login')
      return
    }
    setBusy(true)
    setMessage({ type: '', text: '' })
    try {
      const result = await api('/api/bookings', {
        method: 'POST',
        body: { showId: Number(showId), showSeatIds: selected },
      })
      setBooking(result)
      setSelected([])
    } catch (err) {
      setMessage({ type: 'error', text: err.message })
      setSelected([])
    } finally {
      setBusy(false)
      loadSeats().catch(() => {})
    }
  }

  async function pay() {
    setBusy(true)
    try {
      await api(`/api/bookings/${booking.bookingId}/pay`, { method: 'POST' })
      setBooking(null)
      setMessage({ type: 'success', text: 'Payment successful. Your seats are booked.' })
    } catch (err) {
      setMessage({ type: 'error', text: err.message })
    } finally {
      setBusy(false)
      loadSeats().catch(() => {})
    }
  }

  async function cancel() {
    setBusy(true)
    try {
      await api(`/api/bookings/${booking.bookingId}/cancel`, { method: 'POST' })
      setBooking(null)
      setMessage({ type: '', text: 'Booking cancelled. The seats are free again.' })
    } catch (err) {
      setMessage({ type: 'error', text: err.message })
    } finally {
      setBusy(false)
      loadSeats().catch(() => {})
    }
  }

  const rows = seats.reduce((acc, seat) => {
    ;(acc[seat.row] ||= []).push(seat)
    return acc
  }, {})

  const count = booking ? booking.showSeatIds.length : selected.length
  const total = show ? (Number(show.price) * count).toFixed(2) : null
  const minutes = String(Math.floor(secondsLeft / 60)).padStart(2, '0')
  const secs = String(secondsLeft % 60).padStart(2, '0')

  return (
    <div>
      <Link to="/">Back to movies</Link>
      <h1 style={{ marginTop: 16 }}>{show ? show.movieTitle : 'Select seats'}</h1>
      {show && (
        <p style={{ color: '#a2a0ab', margin: '4px 0 0' }}>
          {show.theatreName}, {show.screenName}.{' '}
          {new Date(show.startsAt).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}
        </p>
      )}

      {message.text && (
        <p className={`notice ${message.type}`} role="status">
          {message.text}
        </p>
      )}

      <div className="screen-bar" />
      <div className="screen-label">Screen this way</div>

      <div className="seat-grid">
        {Object.entries(rows).map(([row, rowSeats]) => (
          <div className="seat-row" key={row}>
            <span className="row-label">{row}</span>
            {rowSeats.map((seat) => {
              const isSelected = selected.includes(seat.showSeatId)
              const state = isSelected ? 'selected' : seat.status.toLowerCase()
              return (
                <button
                  key={seat.showSeatId}
                  type="button"
                  className={`seat ${state}`}
                  disabled={seat.status !== 'AVAILABLE' || !!booking}
                  aria-pressed={isSelected}
                  aria-label={`Seat ${seat.row}${seat.number}, ${state}`}
                  onClick={() => toggle(seat)}
                >
                  {seat.number}
                </button>
              )
            })}
          </div>
        ))}
      </div>

      <div className="legend">
        <span><i className="swatch available" /> Available</span>
        <span><i className="swatch selected" /> Selected</span>
        <span><i className="swatch held" /> Held by someone</span>
        <span><i className="swatch booked" /> Booked</span>
      </div>

      <div className="panel">
        {booking ? (
          <>
            <p style={{ margin: 0 }}>
              <strong>{count} seat(s) held for you.</strong> Pay within{' '}
              <strong>{minutes}:{secs}</strong> or they are released.
            </p>
            <p style={{ margin: '4px 0 12px' }}>Total: Rs {total}</p>
            <div className="actions">
              <button type="button" onClick={pay} disabled={busy}>Pay Rs {total}</button>
              <button type="button" className="secondary" onClick={cancel} disabled={busy}>
                Cancel booking
              </button>
            </div>
          </>
        ) : (
          <>
            <p style={{ margin: '0 0 12px' }}>
              {selected.length === 0
                ? `Pick up to ${MAX_SEATS} seats.`
                : `${selected.length} seat(s) selected. Total: Rs ${total}`}
            </p>
            <button type="button" onClick={hold} disabled={selected.length === 0 || busy}>
              Hold seats
            </button>
          </>
        )}
      </div>
    </div>
  )
}