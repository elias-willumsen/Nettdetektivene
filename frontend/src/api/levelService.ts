import api from './index'
import type { IntroNote, LevelData } from '@/stores/levelStore'

export const levelApi = {
  fetchIntro: (locationId: number) =>
      api.get<IntroNote>(`/locations/${locationId}/intro`),

  fetchLevel: (locationId: number, levelNumber: number) =>
      api.get<LevelData>(`/locations/${locationId}/level/${levelNumber}`),
}