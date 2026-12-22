import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api'

export default function Shows() {
  const { movieId } = useParams()
  const [shows, setShows] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api(`/api/shows?movieId=${movieId}`)
      .then(setShows)
      .catch((err) => setError(err.message))
  }, [movieId])

  const title = shows && shows.length > 0 ? shows[0].movieTitle : 'Shows'

  return (
    <div>
      <Link to="/">Back to movies</Link>
      <h1 style={{ marginTop: 16 }}>{title}</h1>

      <h2>Choose a show</h2>
      {error && <div style={{ color: '#ff8a9a' }}>{error}</div>}
      {shows && shows.length === 0 && (
        <p>No shows are scheduled for this movie yet.</p>
      )}
      <ul>
        {(shows || []).map((s) => (
          <li
            key={s.id}
            style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}
          >
            <span>
              <strong>{new Date(s.startsAt).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}</strong>
              <br />
              <small style={{ color: '#a2a0ab' }}>
                {s.theatreName}, {s.screenName}. Rs {s.price} per seat
              </small>
            </span>
            <Link to={`/shows/${s.id}`}>Select seats</Link>
          </li>
        ))}
      </ul>
    </div>
  )
}