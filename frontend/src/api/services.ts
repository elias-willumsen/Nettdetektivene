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
export interface StartSessionResponse {
    id: string
}

export interface SubmitTaskPayload {
    stopPointIndex: number
    taskNumber: number
    correct: boolean
    feedbackKey?:string
}

export interface SubmitTaskResponse {
    success: boolean
    explanation: string
    stopPointCompleted: boolean
}

export const gameApi = {
  startSession: () =>
    api.post<StartSessionResponse>('/game/sessions'),

  submitTask: (sessionId: string, payload: SubmitTaskPayload) =>
    api.post<SubmitTaskResponse>(
      `/game/sessions/${sessionId}/tasks`,
      payload
    ),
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
  register: (payload: RegisterPayload) => api.post<MessageResponse>('/auth/register', payload),
  login: (username: string, password: string) =>
    api.post<LoginResponse>('/auth/login', { username, password }),
}
