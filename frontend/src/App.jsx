import { Routes, Route } from 'react-router-dom'
import Home from './pages/Home'
import Login from './pages/Login'
import Shows from './pages/Shows'
import SeatPicker from './pages/SeatPicker'
import MyBookings from './pages/MyBookings'
import Admin from './pages/Admin'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/movies/:movieId" element={<Shows />} />
      <Route path="/shows/:showId" element={<SeatPicker />} />
      <Route path="/my-bookings" element={<MyBookings />} />
      <Route path="/admin" element={<Admin />} />
    </Routes>
  )
}