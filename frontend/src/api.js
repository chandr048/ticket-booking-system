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
  const res = await fetch(path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(auth ? { Authorization: `Bearer ${auth.token}` } : {}),
    },
    body: options.body ? JSON.stringify(options.body) : undefined,
  })
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    throw new Error(data?.message || `Request failed (${res.status})`)
  }
  return data
}