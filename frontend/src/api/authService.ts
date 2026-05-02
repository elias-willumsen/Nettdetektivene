import api from './index'
import type { SystemRole } from '@/types/systemRole'

export interface RegisterPayload {
  username: string
  password: string
  firstName: string
  lastName: string
  role: SystemRole
  schools: string
}

export interface RegisterResponse {
  message: string
}

export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  accessTokenExpiresAt: string
  refreshTokenExpiresAt: string
  username: string
  role: SystemRole
}

export const authApi = {
  register: (payload: RegisterPayload) => api.post<RegisterResponse>('/auth/register', payload),

  login: (payload: LoginPayload) => api.post<LoginResponse>('/auth/login', payload),

  /** The refresh token is sent automatically via the httpOnly cookie — no request body needed. */
  refresh: () => api.post<LoginResponse>('/auth/refresh'),

  /** The refresh token is sent automatically via the httpOnly cookie — no request body needed. */
  logout: () => api.post('/auth/logout'),
}
