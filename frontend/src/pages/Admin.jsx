import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, getAuth } from '../api'
import './admin.css'

function Field({ label, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
    </label>
  )
}

const emptyMovie = { title: '', durationMin: '', language: '' }
const emptyScreen = { theatreName: '', city: '', name: '', rows: 5, seatsPerRow: 10 }
const emptyShow = { movieId: '', screenId: '', startsAt: '', price: '' }

export default function Admin() {
  const auth = getAuth()
  const [movies, setMovies] = useState([])
  const [screens, setScreens] = useState([])
  const [notice, setNotice] = useState({ type: '', text: '' })
  const [movie, setMovie] = useState(emptyMovie)
  const [screen, setScreen] = useState(emptyScreen)
  const [show, setShow] = useState(emptyShow)

  function refresh() {
    api('/api/movies').then(setMovies).catch(() => {})
    api('/api/screens').then(setScreens).catch(() => {})
  }

  useEffect(refresh, [])

  async function submit(e, path, makeBody, doneText, reset) {
    e.preventDefault()
    setNotice({ type: '', text: '' })
    try {
      await api(path, { method: 'POST', body: makeBody() })
      setNotice({ type: 'success', text: doneText })
      reset()
      refresh()
    } catch (err) {
      setNotice({ type: 'error', text: err.message })
    }
  }

  const bind = (state, setState) => (e) =>
    setState({ ...state, [e.target.name]: e.target.value })

  if (auth?.role !== 'ADMIN') {
    return (
      <div>
        <h1>Admin</h1>
        <p>This page is for admins only.</p>
        <Link to="/">Back to movies</Link>
      </div>
    )
  }

  return (
    <div>
      <Link to="/">Back to movies</Link>
      <h1 style={{ marginTop: 16 }}>Admin</h1>

      {notice.text && (
        <p className={`notice ${notice.type}`} role="status">
          {notice.text}
        </p>
      )}

      <section className="card">
        <h2>Add a movie</h2>
        <form
          onSubmit={(e) =>
            submit(
              e,
              '/api/movies',
              () => ({
                title: movie.title,
                durationMin: Number(movie.durationMin),
                language: movie.language || null,
              }),
              'Movie added.',
              () => setMovie(emptyMovie),
            )
          }
        >
          <Field label="Title">
            <input name="title" value={movie.title} onChange={bind(movie, setMovie)} required />
          </Field>
          <div className="form-grid">
            <Field label="Duration (minutes)">
              <input name="durationMin" type="number" min="1" value={movie.durationMin} onChange={bind(movie, setMovie)} required />
            </Field>
            <Field label="Language">
              <input name="language" value={movie.language} onChange={bind(movie, setMovie)} />
            </Field>
          </div>
          <button type="submit">Add movie</button>
        </form>
      </section>

      <section className="card">
        <h2>Add a screen</h2>
        <p className="hint">Seats are created automatically: rows are lettered A, B, C and so on.</p>
        <form
          onSubmit={(e) =>
            submit(
              e,
              '/api/screens',
              () => ({
                theatreName: screen.theatreName,
                city: screen.city,
                name: screen.name,
                rows: Number(screen.rows),
                seatsPerRow: Number(screen.seatsPerRow),
              }),
              'Screen and seats created.',
              () => setScreen(emptyScreen),
            )
          }
        >
          <div className="form-grid">
            <Field label="Theatre name">
              <input name="theatreName" value={screen.theatreName} onChange={bind(screen, setScreen)} required />
            </Field>
            <Field label="City">
              <input name="city" value={screen.city} onChange={bind(screen, setScreen)} required />
            </Field>
            <Field label="Screen name">
              <input name="name" value={screen.name} onChange={bind(screen, setScreen)} required />
            </Field>
            <span />
            <Field label="Rows (1 to 26)">
              <input name="rows" type="number" min="1" max="26" value={screen.rows} onChange={bind(screen, setScreen)} required />
            </Field>
            <Field label="Seats per row (1 to 30)">
              <input name="seatsPerRow" type="number" min="1" max="30" value={screen.seatsPerRow} onChange={bind(screen, setScreen)} required />
            </Field>
          </div>
          <button type="submit">Add screen</button>
        </form>
      </section>

      <section className="card">
        <h2>Schedule a show</h2>
        <form
          onSubmit={(e) =>
            submit(
              e,
              '/api/shows',
              () => ({
                movieId: Number(show.movieId),
                screenId: Number(show.screenId),
                startsAt: new Date(show.startsAt).toISOString(),
                price: Number(show.price),
              }),
              'Show scheduled.',
              () => setShow(emptyShow),
            )
          }
        >
          <div className="form-grid">
            <Field label="Movie">
              <select name="movieId" value={show.movieId} onChange={bind(show, setShow)} required>
                <option value="">Choose a movie</option>
                {movies.map((m) => (
                  <option key={m.id} value={m.id}>{m.title}</option>
                ))}
              </select>
            </Field>
            <Field label="Screen">
              <select name="screenId" value={show.screenId} onChange={bind(show, setShow)} required>
                <option value="">Choose a screen</option>
                {screens.map((s) => (
                  <option key={s.id} value={s.id}>{s.theatreName}, {s.name}</option>
                ))}
              </select>
            </Field>
            <Field label="Starts at">
              <input name="startsAt" type="datetime-local" value={show.startsAt} onChange={bind(show, setShow)} required />
            </Field>
            <Field label="Price per seat (Rs)">
              <input name="price" type="number" min="1" step="0.01" value={show.price} onChange={bind(show, setShow)} required />
            </Field>
          </div>
          <button type="submit">Schedule show</button>
        </form>
      </section>
    </div>
  )
}