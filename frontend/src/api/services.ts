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

export const authApi = {
    register: (payload: RegisterPayload) => api.post<MessageResponse>('/auth/register', payload)
}