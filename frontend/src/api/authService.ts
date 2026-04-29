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
  refreshToken: string
  accessTokenExpiresAt: string
  refreshTokenExpiresAt: string
  username: string
  role: SystemRole
}

export interface RefreshTokenPayload {
  refreshToken: string
}

export const authApi = {
  register: (payload: RegisterPayload) =>
    api.post<RegisterResponse>('http://localhost:8080/auth/register', payload),

  login: (payload: LoginPayload) =>
    api.post<LoginResponse>('http://localhost:8080/auth/login', payload),

  refresh: (payload: RefreshTokenPayload) =>
    api.post<LoginResponse>('http://localhost:8080/auth/refresh', payload),

  logout: (payload: RefreshTokenPayload) =>
    api.post('http://localhost:8080/auth/logout', payload),
}
