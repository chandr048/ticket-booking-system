import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, getAuth, clearAuth } from '../api'

export default function Home() {
  const [movies, setMovies] = useState([])
  const [error, setError] = useState('')
  const auth = getAuth()
  const navigate = useNavigate()

  useEffect(() => {
    api('/api/movies').then(setMovies).catch((err) => setError(err.message))
  }, [])

  function logout() {
    clearAuth()
    navigate('/login')
  }

  return (
    <div>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}>
        <h1>Ticket Booking</h1>
        {auth ? (
          <div style={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: 12, justifyContent: 'flex-end' }}>
            <span>Hi, {auth.name}</span>
            <Link to="/my-bookings">My bookings</Link>
            {auth.role === 'ADMIN' && <Link to="/admin">Admin</Link>}
            <button onClick={logout}>Log out</button>
          </div>
        ) : (
          <Link to="/login">Log in</Link>
        )}
      </header>

      <h2>Now showing</h2>
      {error && <div style={{ color: '#ff8a9a' }}>{error}</div>}
      {movies.length === 0 && !error && <p>No movies yet.</p>}
      <ul>
        {movies.map((m) => (
          <li key={m.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}>
            <span>
              <strong>{m.title}</strong>
              <br />
              <small style={{ color: '#a2a0ab' }}>
                {m.durationMin} min{m.language ? `, ${m.language}` : ''}
              </small>
            </span>
            <Link to={`/movies/${m.id}`}>Book tickets</Link>
          </li>
        ))}
      </ul>
    </div>
  )
}