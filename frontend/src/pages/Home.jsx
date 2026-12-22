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
    <div style={{ maxWidth: 700, margin: '40px auto', fontFamily: 'sans-serif' }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Ticket Booking</h1>
        {auth ? (
          <div>
            Hi, {auth.name} ({auth.role}){' '}
            <button onClick={logout}>Log out</button>
          </div>
        ) : (
          <Link to="/login">Log in</Link>
        )}
      </header>

      <h2>Now showing</h2>
      {error && <div style={{ color: 'crimson' }}>{error}</div>}
      {movies.length === 0 && !error && <p>No movies yet.</p>}
      <ul>
        {movies.map((m) => (
          <li key={m.id}>
            {m.title} · {m.durationMin} min{m.language ? ` · ${m.language}` : ''}
          </li>
        ))}
      </ul>
    </div>
  )
}