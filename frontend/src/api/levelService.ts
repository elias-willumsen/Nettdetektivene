import api from './index'

export interface IntroNote {
  title: string
  text: string
}

export interface LevelResponse {
  level: number
  taskType: string
  description?: string
  explanation: string
  content: any
  options?: any[]
}

export const levelApi = {
  fetchIntro: (locationId: number) =>
    api.get<IntroNote>(`/locations/${locationId}/intro`),

  fetchLevel: (locationId: number, levelNumber: number) =>
    api.get<LevelResponse>(`/locations/${locationId}/level/${levelNumber}`),
}