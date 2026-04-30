import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

import { useAuthStore } from '../auth'
import { authApi } from '@/api/authService'
import { SystemRole } from '@/types/systemRole'

vi.mock('@/api/authService', () => ({
  authApi: {
    login: vi.fn(),
    logout: vi.fn(),
    refresh: vi.fn(),
  },
}))

type LoginApiResponse = Awaited<ReturnType<typeof authApi.login>>
type LogoutApiResponse = Awaited<ReturnType<typeof authApi.logout>>
type RefreshApiResponse = Awaited<ReturnType<typeof authApi.refresh>>

const createLoginApiResponse = (): LoginApiResponse =>
  ({
    data: {
      accessToken: 'new-access',
      refreshToken: 'new-refresh',
      accessTokenExpiresAt: '2026-05-01T10:00:00Z',
      refreshTokenExpiresAt: '2026-06-01T10:00:00Z',
      username: 'bob',
      role: SystemRole.PUPIL,
    },
  }) as LoginApiResponse

const createLogoutApiResponse = (): LogoutApiResponse => ({}) as LogoutApiResponse
const createRefreshApiResponse = (): RefreshApiResponse =>
  ({
    data: {
      accessToken: 'refreshed-access',
      refreshToken: 'refreshed-refresh',
      accessTokenExpiresAt: '2026-05-01T10:05:00Z',
      refreshTokenExpiresAt: '2026-06-01T10:05:00Z',
      username: 'bob',
      role: SystemRole.PUPIL,
    },
  }) as RefreshApiResponse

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

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.stubGlobal('localStorage', createLocalStorageMock())
    localStorage.clear()
    vi.clearAllMocks()
    vi.useFakeTimers()
    vi.setSystemTime(new Date('2026-05-01T10:00:00Z'))
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('initializes with unauthenticated state when localStorage is empty', () => {
    const store = useAuthStore()

    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('reads existing session from localStorage on initialization', () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.TEACHER)
    localStorage.setItem('username', 'alice')

    const store = useAuthStore()

    expect(store.isAuthenticated).toBe(true)
    expect(store.token).toBe('access-123')
    expect(store.refreshToken).toBe('refresh-123')
    expect(store.accessTokenExpiresAt).toBe('2026-05-01T10:05:00Z')
    expect(store.refreshTokenExpiresAt).toBe('2026-06-01T10:05:00Z')
    expect(store.role).toBe(SystemRole.TEACHER)
    expect(store.username).toBe('alice')
  })

  it('login stores session in state and localStorage', async () => {
    vi.mocked(authApi.login).mockResolvedValue(createLoginApiResponse())

    const store = useAuthStore()
    const session = await store.login({ username: 'bob', password: 'secret' })

    expect(authApi.login).toHaveBeenCalledWith({ username: 'bob', password: 'secret' })
    expect(session.role).toBe(SystemRole.PUPIL)
    expect(store.isAuthenticated).toBe(true)
    expect(store.token).toBe('new-access')
    expect(store.refreshToken).toBe('new-refresh')
    expect(store.accessTokenExpiresAt).toBe('2026-05-01T10:00:00Z')
    expect(store.refreshTokenExpiresAt).toBe('2026-06-01T10:00:00Z')
    expect(store.role).toBe(SystemRole.PUPIL)
    expect(store.username).toBe('bob')
    expect(localStorage.getItem('token')).toBe('new-access')
    expect(localStorage.getItem('refreshToken')).toBe('new-refresh')
    expect(localStorage.getItem('accessTokenExpiresAt')).toBe('2026-05-01T10:00:00Z')
    expect(localStorage.getItem('refreshTokenExpiresAt')).toBe('2026-06-01T10:00:00Z')
    expect(localStorage.getItem('role')).toBe(SystemRole.PUPIL)
    expect(localStorage.getItem('username')).toBe('bob')
  })

  it('logout calls API when refresh token exists and clears session', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.TEACHER)
    localStorage.setItem('username', 'alice')

    vi.mocked(authApi.logout).mockResolvedValue(createLogoutApiResponse())

    const store = useAuthStore()
    await store.logout()

    expect(authApi.logout).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.accessTokenExpiresAt).toBeNull()
    expect(store.refreshTokenExpiresAt).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('refreshToken')).toBeNull()
    expect(localStorage.getItem('accessTokenExpiresAt')).toBeNull()
    expect(localStorage.getItem('refreshTokenExpiresAt')).toBeNull()
    expect(localStorage.getItem('role')).toBeNull()
    expect(localStorage.getItem('username')).toBeNull()
  })

  it('logout clears local session even if API logout fails', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'eve')

    vi.mocked(authApi.logout).mockRejectedValue(new Error('Server down'))

    const store = useAuthStore()
    await expect(store.logout()).rejects.toThrow('Server down')

    expect(authApi.logout).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.accessTokenExpiresAt).toBeNull()
    expect(store.refreshTokenExpiresAt).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('logout skips API call when refresh token is missing', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:05:00Z')
    localStorage.setItem('role', SystemRole.TEACHER)
    localStorage.setItem('username', 'teacher1')

    const store = useAuthStore()
    await store.logout()

    expect(authApi.logout).not.toHaveBeenCalled()
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.accessTokenExpiresAt).toBeNull()
    expect(store.refreshTokenExpiresAt).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('refreshSession updates tokens and schedules refresh', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:00:10Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:00:10Z')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')

    vi.mocked(authApi.refresh).mockResolvedValue(createRefreshApiResponse())

    const store = useAuthStore()
    await store.refreshSession()

    expect(authApi.refresh).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
    expect(store.token).toBe('refreshed-access')
    expect(store.refreshToken).toBe('refreshed-refresh')
    expect(store.accessTokenExpiresAt).toBe('2026-05-01T10:05:00Z')
    expect(store.refreshTokenExpiresAt).toBe('2026-06-01T10:05:00Z')
    expect(store.role).toBe(SystemRole.PUPIL)
    expect(store.username).toBe('bob')

    await vi.runOnlyPendingTimersAsync()
    expect(authApi.refresh).toHaveBeenCalledTimes(2)
  })

  it('refreshSession clears session when refresh token is missing', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')

    const store = useAuthStore()
    await store.refreshSession()

    expect(authApi.refresh).not.toHaveBeenCalled()
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.accessTokenExpiresAt).toBeNull()
    expect(store.refreshTokenExpiresAt).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('refreshSession clears session when refresh fails', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')

    vi.mocked(authApi.refresh).mockRejectedValue(new Error('Refresh failed'))

    const store = useAuthStore()
    await store.refreshSession()

    expect(authApi.refresh).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBeNull()
    expect(store.refreshToken).toBeNull()
    expect(store.accessTokenExpiresAt).toBeNull()
    expect(store.refreshTokenExpiresAt).toBeNull()
    expect(store.role).toBeNull()
    expect(store.username).toBeNull()
  })

  it('schedules refresh 30 seconds before expiry', () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', '2026-05-01T10:01:00Z')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:01:00Z')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')

    vi.mocked(authApi.refresh).mockResolvedValue(createRefreshApiResponse())

    useAuthStore()

    expect(authApi.refresh).not.toHaveBeenCalled()
    vi.advanceTimersByTime(29_000)
    expect(authApi.refresh).not.toHaveBeenCalled()
    vi.advanceTimersByTime(1_000)
    expect(authApi.refresh).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
  })

  it('refreshes immediately when access token expiry is invalid', async () => {
    localStorage.setItem('token', 'access-123')
    localStorage.setItem('refreshToken', 'refresh-123')
    localStorage.setItem('accessTokenExpiresAt', 'invalid')
    localStorage.setItem('refreshTokenExpiresAt', '2026-06-01T10:01:00Z')
    localStorage.setItem('role', SystemRole.PUPIL)
    localStorage.setItem('username', 'bob')

    vi.mocked(authApi.refresh).mockResolvedValue(createRefreshApiResponse())

    useAuthStore()

    await vi.runOnlyPendingTimersAsync()
    expect(authApi.refresh).toHaveBeenCalledWith({ refreshToken: 'refresh-123' })
  })
})
