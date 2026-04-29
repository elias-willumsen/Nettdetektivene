import api from './index'

export type AvatarGender = 'Jente' | 'Gutt'

export interface AvatarObjectOption {
  key: string
  name: string
  unlocked: boolean
  equipped: boolean
}

export interface AvatarResponse {
  gender: AvatarGender
  skinColor: string
  hairColor: string
  eyeColor: string
  clothingColor: string
  displayName: string
  equippedObjectKey: string | null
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
