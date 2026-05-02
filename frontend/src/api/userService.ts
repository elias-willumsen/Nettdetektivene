import api from './index'
import type { SystemRole } from '@/types/systemRole'

export interface CreateUserPayload {
  username: string
  password: string
  firstName: string
  lastName: string
  role: SystemRole
}

export interface UpdateUserPayload {
  firstName?: string
  lastName?: string
}

export interface User {
  id: string
  username: string
  firstName: string
  lastName: string
  role: SystemRole
  enabled: boolean
  createdAt: string
}

export interface UserListResponse {
  users: User[]
}

export const userApi = {
  // Create new user (Teacher role required)
  create: (payload: CreateUserPayload) => api.post<User>('/users', payload),

  // Get authenticated user's profile
  getMe: () => api.get<User>('/users/me'),

  // List all users in school (Teacher role required)
  list: () => api.get<UserListResponse>('/users'),

  // Disable user (Teacher role required)
  disable: (username: string) => api.patch(`/users/${username}/disable`),

  // Enable user (Teacher role required)
  enable: (username: string) => api.patch(`/users/${username}/enable`),

  // Update user profile (Teacher role required)
  update: (username: string, payload: UpdateUserPayload) =>
    api.patch<User>(`/users/${username}`, payload),

  // Delete user (Teacher role required)
  delete: (username: string) => api.delete(`/users/${username}`),
}
