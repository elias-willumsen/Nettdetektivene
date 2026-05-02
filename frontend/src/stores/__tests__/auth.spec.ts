import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

import { useAuthStore } from '../auth'
import { authApi } from '@/api/authService'
import { accessTokenRef } from '@/api/tokenRef'
import { SystemRole } from '@/types/systemRole'
import type { AxiosResponse } from 'axios'
import type { LoginResponse } from '@/api/authService'

vi.mock('@/api/authService', () => ({
  authApi: {
    login: vi.fn(),
    logout: vi.fn(),
    refresh: vi.fn(),
  },
}))

const makeLoginResponse = (
  accessTokenExpiresAt = '2026-05-01T10:00:00Z',
): AxiosResponse<LoginResponse> =>
  ({
    data: {
      accessToken: 'new-access',
      accessTokenExpiresAt,
      refreshTokenExpiresAt: '2026-06-01T10:00:00Z',
      username: 'bob',
      role: SystemRole.PUPIL,
    },
  }) as unknown as AxiosResponse<LoginResponse>

const makeRefreshResponse = (): AxiosResponse<LoginResponse> =>
  ({
    data: {
      accessToken: 'refreshed-access',
      accessTokenExpiresAt: '2026-05-01T10:05:00Z',
      refreshTokenExpiresAt: '2026-06-01T10:05:00Z',
      username: 'bob',
      role: SystemRole.PUPIL,
    },
  }) as unknown as AxiosResponse<LoginResponse>

const makeLocalStorageMock = () => {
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

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.stubGlobal('localStorage', makeLocalStorageMock())
    localStorage.clear()
    accessTokenRef.value = null
    vi.clearAllMocks()
    // Default: refresh rejects (simulates no httpOnly cookie present in unit tests)
    vi.mocked(authApi.refresh).mockRejectedValue(new Error('No cookie'))
    vi.useFakeTimers()
    vi.setSystemTime(new Date('2026-05-01T10:00:00Z'))
  })

  afterEach(() => {
    accessTokenRef.value = null
    vi.useRealTimers()
  })

  it('initializes with unauthenticated state when localStorage is empty', async () => {
    const store = useAuthStore()
    await store.waitForInit()

    expect(store.isAuthenticated).toBe(false)
    expect(accessTokenRef.value).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('restores session from httpOnly cookie when session metadata exists in localStorage', async () => {
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.TEACHER)
    localStorage.setItem('username', 'alice')
    vi.mocked(authApi.refresh).mockResolvedValue(makeRefreshResponse())

    const store = useAuthStore()
    await store.waitForInit()

    expect(store.isAuthenticated).toBe(true)
    expect(accessTokenRef.value).toBe('refreshed-access')
    expect(store.role).toBe(SystemRole.PUPIL)
    expect(store.username).toBe('bob')
  })

  it('clears session when cookie-based restore fails during init', async () => {
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')
    vi.mocked(authApi.refresh).mockRejectedValue(new Error('Cookie expired'))

    const store = useAuthStore()
    await store.waitForInit()

    expect(store.isAuthenticated).toBe(false)
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('login stores session in memory and persists metadata (not tokens) to localStorage', async () => {
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse())

    const store = useAuthStore()
    await store.waitForInit()
    const session = await store.login({ username: 'bob', password: 'secret' })

    expect(authApi.login).toHaveBeenCalledWith({ username: 'bob', password: 'secret' })
    expect(session.role).toBe(SystemRole.PUPIL)
    expect(store.isAuthenticated).toBe(true)
    expect(accessTokenRef.value).toBe('new-access')
    expect(store.accessTokenExpiresAt).toBe('2026-05-01T10:00:00Z')
    expect(store.refreshTokenExpiresAt).toBe('2026-06-01T10:00:00Z')
    expect(store.role).toBe(SystemRole.PUPIL)
    expect(store.username).toBe('bob')
    expect(localStorage.getItem('accessTokenExpiresAt')).toBe('2026-05-01T10:00:00Z')
    expect(localStorage.getItem('refreshTokenExpiresAt')).toBe('2026-06-01T10:00:00Z')
    expect(localStorage.getItem('role')).toBe(SystemRole.PUPIL)
    expect(localStorage.getItem('username')).toBe('bob')
    // Tokens must never be stored in localStorage
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('refreshToken')).toBeNull()
  })

  it('logout calls API with no body and clears session', async () => {
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse())
    vi.mocked(authApi.logout).mockResolvedValue({} as unknown as Awaited<ReturnType<typeof authApi.logout>>)

    const store = useAuthStore()
    await store.waitForInit()
    await store.login({ username: 'bob', password: 'secret' })
    await store.logout()

    expect(authApi.logout).toHaveBeenCalledWith()
    expect(store.isAuthenticated).toBe(false)
    expect(accessTokenRef.value).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
    expect(localStorage.getItem('accessTokenExpiresAt')).toBeNull()
    expect(localStorage.getItem('role')).toBeNull()
    expect(localStorage.getItem('username')).toBeNull()
  })

  it('logout clears local session even if API call fails', async () => {
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse())
    vi.mocked(authApi.logout).mockRejectedValue(new Error('Server down'))

    const store = useAuthStore()
    await store.waitForInit()
    await store.login({ username: 'bob', password: 'secret' })
    await expect(store.logout()).rejects.toThrow('Server down')

    expect(store.isAuthenticated).toBe(false)
    expect(accessTokenRef.value).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('refreshSession calls API with no body and updates session', async () => {
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse())
    vi.mocked(authApi.refresh).mockResolvedValue(makeRefreshResponse())

    const store = useAuthStore()
    await store.waitForInit()
    await store.login({ username: 'bob', password: 'secret' })

    vi.clearAllMocks()
    vi.mocked(authApi.refresh).mockResolvedValue(makeRefreshResponse())
    await store.refreshSession()

    expect(authApi.refresh).toHaveBeenCalledWith()
    expect(accessTokenRef.value).toBe('refreshed-access')
    expect(store.accessTokenExpiresAt).toBe('2026-05-01T10:05:00Z')
    expect(store.role).toBe(SystemRole.PUPIL)
    expect(store.username).toBe('bob')
  })

  it('refreshSession clears session when refresh fails', async () => {
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse())
    vi.mocked(authApi.refresh).mockRejectedValue(new Error('Refresh failed'))

    const store = useAuthStore()
    await store.waitForInit()
    await store.login({ username: 'bob', password: 'secret' })
    await store.refreshSession()

    expect(store.isAuthenticated).toBe(false)
    expect(accessTokenRef.value).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('schedules refresh 30 seconds before access token expiry', async () => {
    // Login with token that expires in 60 seconds — refresh should fire at T+30s
    vi.mocked(authApi.login).mockResolvedValue(makeLoginResponse('2026-05-01T10:01:00Z'))
    vi.mocked(authApi.refresh).mockResolvedValue(makeRefreshResponse())

    const store = useAuthStore()
    await store.waitForInit()

    vi.clearAllMocks()
    vi.mocked(authApi.refresh).mockResolvedValue(makeRefreshResponse())

    await store.login({ username: 'bob', password: 'secret' })

    expect(authApi.refresh).not.toHaveBeenCalled()
    vi.advanceTimersByTime(29_000)
    expect(authApi.refresh).not.toHaveBeenCalled()
    vi.advanceTimersByTime(1_000)
    expect(authApi.refresh).toHaveBeenCalledTimes(1)
    expect(authApi.refresh).toHaveBeenCalledWith()
  })
})
