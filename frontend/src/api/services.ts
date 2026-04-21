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

export const testApi = {
    test: () => api.get('/test')
}

export const testApi2 = {
    test: () => api.get('/test2')
}

export const testApi3 = {
    test: () => api.get('/test3')
}

export const authApi = {
    register: (payload: RegisterPayload) => api.post<MessageResponse>('/auth/register', payload)
}