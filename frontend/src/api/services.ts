import api from './index'

export interface RegisterPayload {
    username: string
    password: string
    firstName: string
    lastName: string
    role: 'PUPIL' | 'TEACHER'
    schools: string
}

export interface MessageResponse {
    message: string
}

export interface LoginResponse {
    accessToken: string
    refreshToken: string
    accessTokenExpiresAt: string
    refreshTokenExpiresAt: string
    username: string
    role: 'PUPIL' | 'TEACHER'
}

export const authApi = {
    register: (payload: RegisterPayload) => api.post<MessageResponse>('/auth/register', payload),
    login: (username: string, password: string) => api.post<LoginResponse>('/auth/login', { username, password }),
}