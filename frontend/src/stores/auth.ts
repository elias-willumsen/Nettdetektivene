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
  const role = ref<SystemRole | null>((localStorage.getItem('role') as SystemRole | null) ?? null)
  const username = ref<string | null>(localStorage.getItem('username'))

  const isAuthenticated = computed(() => !!token.value)

  function setSession(session: LoginResponse) {
    token.value = session.accessToken
    refreshToken.value = session.refreshToken
    role.value = session.role
    username.value = session.username

    localStorage.setItem('token', session.accessToken)
    localStorage.setItem('refreshToken', session.refreshToken)
    localStorage.setItem('role', session.role)
    localStorage.setItem('username', session.username)
  }

  function clearSession() {
    token.value = null
    refreshToken.value = null
    role.value = null
    username.value = null

    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('role')
    localStorage.removeItem('username')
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

  return {
    token,
    refreshToken,
    role,
    username,
    isAuthenticated,
    login,
    logout,
    clearSession,
  }
})
