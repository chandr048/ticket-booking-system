import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, getAuth } from '../api'

export default function MyBookings() {
  const [bookings, setBookings] = useState(null)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    if (!getAuth()) {
      navigate('/login')
      return
    }
    api('/api/bookings/mine')
      .then(setBookings)
      .catch((err) => {
        setError(err.message)
        if (!getAuth()) navigate('/login')
      })
  }, [navigate])

  return (
    <div>
      <Link to="/">Back to movies</Link>
      <h1 style={{ marginTop: 16 }}>My bookings</h1>

      {error && <p style={{ color: '#ff8a9a' }}>{error}</p>}
      {bookings && bookings.length === 0 && <p>You have no confirmed bookings yet.</p>}

      <ul style={{ marginTop: 20 }}>
        {(bookings || []).map((b) => (
          <li key={b.bookingId}>
            <strong>{b.movieTitle}</strong>
            <br />
            <small style={{ color: '#a2a0ab' }}>
              {b.theatreName}, {b.screenName}.{' '}
              {new Date(b.startsAt).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}
            </small>
            <div style={{ marginTop: 8 }}>
              Seats: <strong>{b.seats.join(', ')}</strong>. Paid: Rs {b.total}
            </div>
            <small style={{ color: '#a2a0ab' }}>Booking #{b.bookingId}</small>
          </li>
        ))}
      </ul>
    </div>
  )
}