import { getToken } from '@/utils/storage'

const configuredBase = import.meta.env.VITE_API_BASE_URL
export const API_BASE = configuredBase === undefined ? '/api' : configuredBase

export class ApiError extends Error {
  constructor(message, status, cause, business = false) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.cause = cause
    this.business = business
  }
}

function buildUrl(path, query) {
  const search = new URLSearchParams()
  Object.entries(query || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.set(key, value)
    }
  })
  const suffix = search.toString()
  return `${API_BASE}${path}${suffix ? `?${suffix}` : ''}`
}

function unwrap(payload) {
  if (payload === null || payload === undefined || Array.isArray(payload)) return payload
  if (typeof payload !== 'object') return payload

  if (Object.hasOwn(payload, 'code')) {
    const success = [1, 200, '1', '200', true].includes(payload.code)
    if (success) return payload.data
    throw new ApiError(payload.msg || payload.message || '操作失败', undefined, undefined, true)
  }

  return Object.hasOwn(payload, 'data') ? payload.data : payload
}

export async function request(method, path, options = {}) {
  const headers = { ...options.headers }
  const init = { method, headers }

  if (options.formData !== undefined) {
    init.body = options.formData
  } else if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json'
    init.body = JSON.stringify(options.body)
  }

  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(buildUrl(path, options.query), init)
  } catch (cause) {
    throw new ApiError(
      '无法连接后端服务，请确认 Spring Boot 已在 8080 端口启动，且 Vite 代理可用',
      undefined,
      cause,
    )
  }

  const contentType = response.headers.get('content-type') || ''
  let payload = null

  if (contentType.includes('application/json')) {
    payload = await response.json().catch(() => null)
  } else {
    const text = await response.text()
    if (text) {
      try {
        payload = JSON.parse(text)
      } catch {
        payload = text
      }
    }
  }

  if (response.status === 401) {
    window.dispatchEvent(new CustomEvent('tlias:unauthorized'))
    throw new ApiError(payload?.msg || '登录已失效，请重新登录', 401)
  }

  if (!response.ok) {
    throw new ApiError(
      payload?.msg || payload?.message || `请求失败（HTTP ${response.status}）`,
      response.status,
    )
  }

  return unwrap(payload)
}

export const http = {
  get: (path, query) => request('GET', path, { query }),
  post: (path, body) => request('POST', path, { body }),
  put: (path, body) => request('PUT', path, { body }),
  delete: (path, query) => request('DELETE', path, { query }),
}

export function connectionLabel() {
  return `${window.location.origin}${API_BASE === '/' ? '' : API_BASE}`
}
