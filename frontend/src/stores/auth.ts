import { computed, ref, watch } from 'vue'
import { defineStore } from 'pinia'
import { authApi, type LoginPayload, type LoginResponse } from '@/api/authService'
import { accessTokenRef } from '@/api/tokenRef'
import type { SystemRole } from '@/types/systemRole'

export const useAuthStore = defineStore('auth', () => {
  // Access token lives only in memory (never persisted). Shared with the Axios
  // interceptor via tokenRef to avoid a circular import.
  const accessTokenExpiresAt = ref<string | null>(localStorage.getItem('accessTokenExpiresAt'))
  const refreshTokenExpiresAt = ref<string | null>(localStorage.getItem('refreshTokenExpiresAt'))
  const role = ref<SystemRole | null>((localStorage.getItem('role') as SystemRole | null) ?? null)
  const username = ref<string | null>(localStorage.getItem('username'))

  // True while the initial silent refresh attempt is in flight.
  const isInitializing = ref(true)

  const isAuthenticated = computed(() => accessTokenRef.value !== null)

  let refreshTimerId: ReturnType<typeof setTimeout> | null = null

  function clearRefreshTimer() {
    if (refreshTimerId) {
      clearTimeout(refreshTimerId)
      refreshTimerId = null
    }
  }

  async function refreshSession() {
    try {
      const response = await authApi.refresh()
      setSession(response.data)
    } catch {
      clearSession()
    }
  }

  function scheduleTokenRefresh() {
    clearRefreshTimer()

    if (!accessTokenExpiresAt.value) {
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
    accessTokenRef.value = session.accessToken
    accessTokenExpiresAt.value = session.accessTokenExpiresAt
    refreshTokenExpiresAt.value = session.refreshTokenExpiresAt
    role.value = session.role
    username.value = session.username

    localStorage.setItem('accessTokenExpiresAt', session.accessTokenExpiresAt)
    localStorage.setItem('refreshTokenExpiresAt', session.refreshTokenExpiresAt)
    localStorage.setItem('role', session.role)
    localStorage.setItem('username', session.username)

    scheduleTokenRefresh()
  }

  function clearSession() {
    accessTokenRef.value = null
    accessTokenExpiresAt.value = null
    refreshTokenExpiresAt.value = null
    role.value = null
    username.value = null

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
    try {
      await authApi.logout()
    } finally {
      clearSession()
    }
  }

  /**
   * Returns a promise that resolves once the initial session restoration attempt completes.
   * Used by the router guard to avoid redirecting to /login on a page refresh before
   * the silent refresh has had a chance to restore the access token from the cookie.
   */
  function waitForInit(): Promise<void> {
    if (!isInitializing.value) return Promise.resolve()
    return new Promise((resolve) => {
      const stop = watch(isInitializing, (val) => {
        if (!val) {
          stop()
          resolve()
        }
      })
    })
  }

  async function initSession() {
    if (accessTokenExpiresAt.value) {
      await refreshSession()
    }
    isInitializing.value = false
  }

  void initSession()

  return {
    accessTokenExpiresAt,
    refreshTokenExpiresAt,
    role,
    username,
    isAuthenticated,
    isInitializing,
    login,
    logout,
    clearSession,
    refreshSession,
    waitForInit,
  }
})
