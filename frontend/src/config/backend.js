// Centralized backend base URL configuration.
// - Development usually points to http://localhost:8123
// - Production can be empty string to use same-origin (/api, /uploads) via Nginx reverse proxy
const fallbackBaseUrl = 'http://localhost:8123'
const envBaseUrl = import.meta.env.VITE_BACKEND_BASE_URL

export const BACKEND_BASE_URL = (envBaseUrl === undefined ? fallbackBaseUrl : envBaseUrl).replace(/\/+$/, '')

let hostPrefix = 'http://localhost:'
try {
  if (BACKEND_BASE_URL) {
    const u = new URL(BACKEND_BASE_URL)
    hostPrefix = `${u.protocol}//${u.hostname}:`
  } else if (typeof window !== 'undefined' && window.location) {
    hostPrefix = `${window.location.protocol}//${window.location.hostname}:`
  }
} catch {
  // keep fallback hostPrefix
}

export const BACKEND_HOST_PREFIX = hostPrefix

