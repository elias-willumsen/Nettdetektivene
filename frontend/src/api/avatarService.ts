import api from './index'

export type AvatarGender = 'Jente' | 'Gutt'

export interface AvatarObjectOption {
  key: string
  name: string
  unlocked: boolean
  equipped: boolean
}

export interface AvatarStopProgress {
  title: string
  completedLevels: number
  totalLevels: number
}

export interface AvatarResponse {
  gender: AvatarGender
  skinColor: string
  hairColor: string
  eyeColor: string
  clothingColor: string
  displayName: string
  equippedObjectKey: string | null
  score: number
  currentLevel: number
  xpToNextLevel: number
  xpProgressPercent: number
  nextRewardKey: string | null
  nextRewardLevel: number | null
  stopProgress: AvatarStopProgress[]
  objects: AvatarObjectOption[]
}

export interface UpdateAvatarPayload {
  gender: AvatarGender
  skinColor: string
  hairColor: string
  eyeColor: string
  clothingColor: string
  displayName: string
  equippedObjectKey: string | null
}

export const avatarApi = {
  getMine: () => api.get<AvatarResponse>('/avatars/me'),
  updateMine: (payload: UpdateAvatarPayload) => api.put<AvatarResponse>('/avatars/me', payload),
}
