import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  authApi,
  type LoginPayload,
  type LoginResponse,
  type RefreshTokenPayload,
} from '@/api/authService'
import type { SystemRole } from '@/types/systemRole'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const refreshToken = ref<string | null>(localStorage.getItem('refreshToken'))
  const accessTokenExpiresAt = ref<string | null>(localStorage.getItem('accessTokenExpiresAt'))
  const refreshTokenExpiresAt = ref<string | null>(localStorage.getItem('refreshTokenExpiresAt'))
  const role = ref<SystemRole | null>((localStorage.getItem('role') as SystemRole | null) ?? null)
  const username = ref<string | null>(localStorage.getItem('username'))

  const isAuthenticated = computed(() => !!token.value)

  let refreshTimerId: ReturnType<typeof setTimeout> | null = null

  function clearRefreshTimer() {
    if (refreshTimerId) {
      clearTimeout(refreshTimerId)
      refreshTimerId = null
    }
  }

  async function refreshSession() {
    if (!refreshToken.value) {
      clearSession()
      return
    }

    try {
      const response = await authApi.refresh({ refreshToken: refreshToken.value })
      setSession(response.data)
    } catch {
      clearSession()
    }
  }

  function scheduleTokenRefresh() {
    clearRefreshTimer()

    if (!refreshToken.value) {
      return
    }

    if (!accessTokenExpiresAt.value) {
      void refreshSession()
      return
    }

    const expiresAt = new Date(accessTokenExpiresAt.value).getTime()
    if (Number.isNaN(expiresAt)) {
      void refreshSession()
      return
    }
    const refreshAt = expiresAt - 30_000
    const delayMs = Math.max(refreshAt - Date.now(), 0)

    refreshTimerId = setTimeout(() => {
      void refreshSession()
    }, delayMs)
  }

  function setSession(session: LoginResponse) {
    token.value = session.accessToken
    refreshToken.value = session.refreshToken
    accessTokenExpiresAt.value = session.accessTokenExpiresAt
    refreshTokenExpiresAt.value = session.refreshTokenExpiresAt
    role.value = session.role
    username.value = session.username

    localStorage.setItem('token', session.accessToken)
    localStorage.setItem('refreshToken', session.refreshToken)
    localStorage.setItem('accessTokenExpiresAt', session.accessTokenExpiresAt)
    localStorage.setItem('refreshTokenExpiresAt', session.refreshTokenExpiresAt)
    localStorage.setItem('role', session.role)
    localStorage.setItem('username', session.username)

    scheduleTokenRefresh()
  }

  function clearSession() {
    token.value = null
    refreshToken.value = null
    accessTokenExpiresAt.value = null
    refreshTokenExpiresAt.value = null
    role.value = null
    username.value = null

    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('accessTokenExpiresAt')
    localStorage.removeItem('refreshTokenExpiresAt')
    localStorage.removeItem('role')
    localStorage.removeItem('username')

    clearRefreshTimer()
  }

  async function login(payload: LoginPayload) {
    const response = await authApi.login(payload)
    setSession(response.data)
    return response.data
  }

  async function logout() {
    const payload: RefreshTokenPayload | null = refreshToken.value
      ? { refreshToken: refreshToken.value }
      : null

    try {
      if (payload) {
        await authApi.logout(payload)
      }
    } finally {
      clearSession()
    }
  }

  scheduleTokenRefresh()

  return {
    token,
    refreshToken,
    accessTokenExpiresAt,
    refreshTokenExpiresAt,
    role,
    username,
    isAuthenticated,
    login,
    logout,
    clearSession,
    refreshSession,
  }
})
