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
export interface IntroNote {
    title: string;
    text: string;
}

export interface LevelResponse {
    level: number;
    taskType: string;
    description?: string;
    explanation: string;
    content: any;
    options?: any[];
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
export const levelApi = {
    fetchIntro: (locationId: number) =>
        api.get<IntroNote>(`/locations/${locationId}/intro`),

    fetchLevel: (locationId: number, levelNumber: number) =>
        api.get<LevelResponse>(`/locations/${locationId}/level/${levelNumber}`),
}

export const authApi = {
  register: (payload: RegisterPayload) => api.post<MessageResponse>('/auth/register', payload),
  login: (username: string, password: string) =>
    api.post<LoginResponse>('/auth/login', { username, password }),
}
