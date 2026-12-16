import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function Restaurant() {
  const [restaurants, setRestaurants] = useState([])
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    async function init() {
      try {
        // 1. Validate user is logged in
        const me = await api.get('/api/auth/me')
        setUser(me.data)

        // 2. Fetch restaurants (paginated -> .content)
        const res = await api.get('/api/restaurants')
        setRestaurants(res.data.content)
      } catch (error) {
        console.error(error)
        navigate('/login') // not authenticated -> login
      } finally {
        setLoading(false)
      }
    }
    init()
  }, [navigate])

  async function handleLogout() {
    try {
      await api.post('/api/auth/logout')
    } catch (_) { /* ignore */ }
    navigate('/login')
  }

  if (loading || !user) {
    return <div style={{ padding: '2rem' }}>Loading...</div>
  }

  return (
    <div style={{ padding: '2rem' }}>
      <h1>Restaurant List</h1>
      <p>Welcome, <strong>{user.username}</strong></p>

      <button onClick={handleLogout} style={{ marginBottom: '1rem' }}>
        Logout
      </button>

      {/* Lab 8 homework: admin-only menu. Shows once /me returns role (LEARNING.md Task 4) */}
      {user.role === 'ROLE_ADMIN' && (
        <p><Link to="/restaurant/add">+ Add Restaurant</Link></p>
      )}

      <table border="1" cellPadding="8"
             style={{ marginTop: '1rem', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#eee' }}>
            <th>Name</th>
            <th>Rating</th>
            <th>Location</th>
          </tr>
        </thead>
        <tbody>
          {restaurants.map((r) => (
            <tr key={r.id}>
              <td>{r.name}</td>
              <td>{r.rating}</td>
              <td>{r.location}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
