import api from './index'

export interface TaskProgressResponse {
  taskNumber: number
  unlocked: boolean
  completed: boolean
}

export interface StopPointProgressResponse {
  stopPointIndex: number
  sequenceNumber: number
  name: string
  unlocked: boolean
  completed: boolean
  tasks: TaskProgressResponse[]
}

export interface GameProgressResponse {
  sessionId: string
  status: string
  stopPoints: StopPointProgressResponse[]
}

export interface TaskAttemptRequest {
  stopPointIndex: number
  taskNumber: number
  correct: boolean
  feedbackKey?: string | null
}

export interface TaskAttemptResponse {
  success: boolean
  message: string
  explanation?: string | null
  canRetry: boolean
  nextTaskUnlocked: boolean
  stopPointCompleted: boolean
  gameCompleted: boolean
}

export interface TaskAttemptWithProgressResponse {
  attempt: TaskAttemptResponse
  progress: GameProgressResponse
}

export const gameApi = {
  getProgress: () =>
    api.get<GameProgressResponse>('http://localhost:8080/game/session'),

  // SEND svar og få oppdatert progresjon tilbake
  submitTask: (payload: TaskAttemptRequest) =>
    api.post<TaskAttemptWithProgressResponse>(
      'http://localhost:8080/game/session/tasks',
      payload,
    ),
}