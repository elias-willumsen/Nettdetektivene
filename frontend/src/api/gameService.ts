import api from './index'

export interface StartGameSessionPayload {
  classroomId?: string
}

export interface GameSession {
  id: string
  userId: string
  startedAt: string
  endedAt?: string
}

export interface SubmitTaskAnswerPayload {
  taskId: string
  answer: unknown
}

export interface TaskSubmissionResponse {
  success: boolean
  message?: string
}

export const gameApi = {
  // Start a new game session
  startSession: (payload: StartGameSessionPayload) =>
    api.post<GameSession>('/game/sessions', payload),

  // Submit a task answer
  submitTask: (sessionId: string, payload: SubmitTaskAnswerPayload) =>
    api.post<TaskSubmissionResponse>(`/game/sessions/${sessionId}/tasks`, payload),
}
