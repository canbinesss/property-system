const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '')

export const API_BASE_URL = apiBaseUrl

export function buildApiUrl(path) {
  if (!path) return apiBaseUrl
  if (/^https?:\/\//i.test(path)) return path
  return `${apiBaseUrl}/${String(path).replace(/^\//, '')}`
}

export function buildAuthUrl(path, token) {
  const url = buildApiUrl(path)
  if (!token || !url.includes('/files/')) return url
  return `${url}${url.includes('?') ? '&' : '?'}token=${encodeURIComponent(token.replace(/^Bearer\s+/i, ''))}`
}
