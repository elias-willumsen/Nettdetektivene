import api from './index'

export interface CreateSchoolPayload {
  name: string
  teacherUsername: string
  teacherPassword: string
  teacherFirstName: string
  teacherLastName: string
}

export interface SchoolResponse {
  schoolId: string
  schoolName: string
  teacherUsername: string
}

export const schoolApi = {
  // Create school and provision initial teacher account
  create: (payload: CreateSchoolPayload) => api.post<SchoolResponse>('/schools', payload),

  // Get authenticated user's school
  getMe: () => api.get<SchoolResponse>('/schools/me'),
}
