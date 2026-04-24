import api from './index'

export interface RegisterPayload {
  username: string
  password: string
  firstName: string
  lastName: string
  role: 'PUPIL' | 'TEACHER'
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
  role: 'PUPIL' | 'TEACHER'
}

export interface RefreshTokenPayload {
  refreshToken: string
}

export const authApi = {
  // Register user
  register: (payload: RegisterPayload) => api.post<RegisterResponse>('/auth/register', payload),

  // Login user
  login: (payload: LoginPayload) => api.post<LoginResponse>('/auth/login', payload),

  // Refresh access token using refresh token
  refresh: (payload: RefreshTokenPayload) => api.post<LoginResponse>('/auth/refresh', payload),

  // Logout user
  logout: (payload: RefreshTokenPayload) => api.post('/auth/logout', payload),
}