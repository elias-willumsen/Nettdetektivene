import { describe, it, expect, beforeEach, vi } from 'vitest'
import { AxiosHeaders, type InternalAxiosRequestConfig } from 'axios'

import { attachAuthHeader, toApiError } from '@/api/index'

const createLocalStorageMock = () => {
  const store = new Map<string, string>()

  return {
    getItem: (key: string) => store.get(key) ?? null,
    setItem: (key: string, value: string) => {
      store.set(key, String(value))
    },
    removeItem: (key: string) => {
      store.delete(key)
    },
    clear: () => {
      store.clear()
    },
  }
}

describe('api auth header helper', () => {
  beforeEach(() => {
    vi.stubGlobal('localStorage', createLocalStorageMock())
    localStorage.clear()
  })

  it('does not attach Authorization when token is missing', () => {
    const config = {
      headers: new AxiosHeaders(),
    } as InternalAxiosRequestConfig

    const result = attachAuthHeader(config)

    expect(result).toBe(config)
    expect((result.headers as AxiosHeaders).has('Authorization')).toBe(false)
  })

  it('attaches Bearer token when token exists', () => {
    localStorage.setItem('token', 'jwt-123')
    const config = {
      headers: new AxiosHeaders(),
    } as InternalAxiosRequestConfig

    const result = attachAuthHeader(config)

    expect((result.headers as AxiosHeaders).get('Authorization')).toBe('Bearer jwt-123')
  })

  it('does not override existing Authorization header', () => {
    localStorage.setItem('token', 'jwt-123')
    const headers = new AxiosHeaders()
    headers.set('Authorization', 'Bearer already-set')
    const config = {
      headers,
    } as InternalAxiosRequestConfig

    const result = attachAuthHeader(config)

    expect((result.headers as AxiosHeaders).get('Authorization')).toBe('Bearer already-set')
  })

  it('attaches token for plain object headers', () => {
    localStorage.setItem('token', 'jwt-123')
    const config = {
      headers: {},
    } as InternalAxiosRequestConfig

    const result = attachAuthHeader(config)
    const headers = result.headers as Record<string, string>

    expect(headers.Authorization).toBe('Bearer jwt-123')
  })
})

describe('api error mapping helper', () => {
  it('uses backend message when available', () => {
    const error = toApiError({
      response: {
        status: 400,
        data: {
          message: 'Custom backend message',
        },
      },
    })

    expect(error.message).toBe('Custom backend message')
    expect(error.status).toBe(400)
  })

  it('falls back to status-based message when backend message is missing', () => {
    const error = toApiError({
      response: {
        status: 404,
        data: {},
      },
    })

    expect(error.message).toBe('Resource not found')
    expect(error.status).toBe(404)
  })

  it('returns network error when request exists but no response', () => {
    const error = toApiError({ request: {} })

    expect(error.message).toBe('Network error, could not reach server')
    expect(error.status).toBeNull()
  })

  it('returns unknown error when neither response nor request exists', () => {
    const error = toApiError({})

    expect(error.message).toBe('Unknown error, please try again')
    expect(error.status).toBeNull()
  })
})
