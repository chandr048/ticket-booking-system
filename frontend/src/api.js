export function getAuth() {
  try {
    return JSON.parse(localStorage.getItem('auth'))
  } catch {
    return null
  }
}

export function saveAuth(auth) {
  localStorage.setItem('auth', JSON.stringify(auth))
}

export function clearAuth() {
  localStorage.removeItem('auth')
}

export async function api(path, options = {}) {
  const auth = getAuth()
  // An old or expired token on /api/auth/* would be rejected, so don't send it there
  const sendToken = auth && !path.startsWith('/api/auth/')

  const res = await fetch(path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(sendToken ? { Authorization: `Bearer ${auth.token}` } : {}),
    },
    body: options.body ? JSON.stringify(options.body) : undefined,
  })

  if (res.status === 401 && sendToken) {
    clearAuth()
    throw new Error('Your session expired. Please log in again.')
  }

  const data = await res.json().catch(() => null)
  if (!res.ok) {
    throw new Error(data?.message || `Request failed (${res.status})`)
  }
  return data
}