import axios, { AxiosHeaders, type InternalAxiosRequestConfig } from 'axios'
import { accessTokenRef } from './tokenRef'

export type ApiError = Error & { status: number | null; data?: unknown }

type InterceptorError = {
  response?: {
    status: number
    data?: { message?: unknown } & Record<string, unknown>
  }
  request?: unknown
}

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

export function attachAuthHeader(config: InternalAxiosRequestConfig): InternalAxiosRequestConfig {
  const url = config.url ?? ''

  if (url.startsWith('/auth/')) {
    return config
  }

  const token = accessTokenRef.value

  if (!token) {
    return config
  }

  if (!config.headers) {
    config.headers = new AxiosHeaders()
  }

  if (config.headers instanceof AxiosHeaders) {
    if (!config.headers.has('Authorization')) {
      config.headers.set('Authorization', `Bearer ${token}`)
    }
    return config
  }

  const headers = config.headers as Record<string, string>
  if (!headers.Authorization) {
    headers.Authorization = `Bearer ${token}`
  }

  return config
}

export function toApiError(error: unknown): ApiError {
  const interceptorError = error as InterceptorError

  if (interceptorError.response) {
    const status = interceptorError.response.status
    const serverMessage = interceptorError.response.data?.message

    let defaultMessage = 'An error occured'

    switch (status) {
      case 400:
        defaultMessage = 'Bad request'
        break
      case 401:
        defaultMessage = 'Unknown user, please log in'
        break
      case 403:
        defaultMessage = 'Not permitted to access'
        break
      case 404:
        defaultMessage = 'Resource not found'
        break
      case 429:
        defaultMessage = 'Too many requests, please try again later'
        break
      case 500:
        defaultMessage = 'Server error, please try again'
        break
      case 503:
        defaultMessage = 'Service unavailable, please try again later'
        break
    }

    const message =
      typeof serverMessage === 'string' && serverMessage.trim().length > 0
        ? serverMessage
        : defaultMessage

    const enrichedError = new Error(message) as ApiError
    enrichedError.status = status
    enrichedError.data = interceptorError.response.data
    return enrichedError
  }

  if (interceptorError.request) {
    const networkError = new Error('Network error, could not reach server') as ApiError
    networkError.status = null
    return networkError
  }

  const unknownError = new Error('Unknown error, please try again') as ApiError
  unknownError.status = null
  return unknownError
}

function isIsoLocalDateTime(value: string): boolean {
  return /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?$/.test(value)
}

function normalizeDateString(value: string): string {
  if (value.endsWith('Z')) {
    return value
  }

  return isIsoLocalDateTime(value) ? `${value}Z` : value
}

function isPlainObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value)
}

function normalizeDates(value: unknown): unknown {
  if (typeof value === 'string') {
    return normalizeDateString(value)
  }

  if (Array.isArray(value)) {
    return value.map((item) => normalizeDates(item))
  }

  if (isPlainObject(value)) {
    const entries = Object.entries(value)

    const allFieldsAreDates =
      entries.length > 0 && entries.every(([, fieldValue]) => typeof fieldValue === 'string')

    if (allFieldsAreDates) {
      return entries.reduce<Record<string, unknown>>((acc, [key, fieldValue]) => {
        acc[key] = normalizeDateString(fieldValue as string)
        return acc
      }, {})
    }

    return entries.reduce<Record<string, unknown>>((acc, [key, fieldValue]) => {
      acc[key] = normalizeDates(fieldValue)
      return acc
    }, {})
  }

  return value
}

api.interceptors.request.use((config) => attachAuthHeader(config))

api.interceptors.response.use(
  (response) => {
    response.data = normalizeDates(response.data)
    return response
  },
  (error) => {
    return Promise.reject(toApiError(error))
  },
)

export default api
