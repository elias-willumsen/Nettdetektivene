import api from './index'

export interface CreateSchoolPayload {
  name: string
  teacherUsername: string
  teacherPassword: string
  teacherFirstName: string
  teacherLastName: string
}

export interface School {
  id: string
  name: string
  createdAt: string
}

export interface SchoolResponse {
  school: School
  message?: string
}

export const schoolApi = {
  // Create school and provision initial teacher account
  create: (payload: CreateSchoolPayload) => api.post<SchoolResponse>('/schools', payload),

  // Get authenticated user's school
  getMe: () => api.get<School>('/schools/me'),
}
