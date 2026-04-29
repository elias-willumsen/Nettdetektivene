import api from './index'
import type { SystemRole } from '@/types/systemRole'

export interface CreateClassroomPayload {
  title: string
  description?: string
}

export interface UpdateClassroomPayload {
  title: string
  description?: string
}

export interface Classroom {
  id: string
  title: string
  description?: string
  createdBy?: string
  teacherUsernames: string[]
  pupilUsernames: string[]
  createdAt: string
  updatedAt: string
}

export interface AddPupilPayload {
  username: string
}

export interface AddTeacherPayload {
  username: string
}

export interface ClassroomMember {
  firstName: string
  lastName: string
  username: string
  active: boolean
  schoolId: string
  role: SystemRole
  createdAt: string
}

export const classroomApi = {
  // Create a new classroom
  create: (payload: CreateClassroomPayload) => api.post<Classroom>('/classrooms', payload),

  // List own classrooms
  list: () => api.get<Classroom[]>('/classrooms'),

  // Get a specific classroom
  getById: (classroomId: string) => api.get<Classroom>(`/classrooms/${classroomId}`),

  // Update classroom
  update: (classroomId: string, payload: UpdateClassroomPayload) =>
    api.put<Classroom>(`/classrooms/${classroomId}`, payload),

  // Add pupil by username
  addPupil: (classroomId: string, payload: AddPupilPayload) =>
    api.post(`/classrooms/${classroomId}/pupils`, payload),

  // Remove pupil
  removePupil: (classroomId: string, username: string) =>
    api.delete(`/classrooms/${classroomId}/pupils/${username}`),

  // Add co-teacher
  addTeacher: (classroomId: string, payload: AddTeacherPayload) =>
    api.post(`/classrooms/${classroomId}/teachers`, payload),

  // List pupils in classroom
  listPupils: (classroomId: string) =>
    api.get<ClassroomMember[]>(`/classrooms/${classroomId}/pupils`),

  // List teachers in classroom
  listTeachers: (classroomId: string) =>
    api.get<ClassroomMember[]>(`/classrooms/${classroomId}/teachers`),

  // Leave classroom
  leave: (classroomId: string) => api.delete(`/classrooms/${classroomId}/leave`),

  // Delete classroom
  delete: (classroomId: string) => api.delete(`/classrooms/${classroomId}`),
}
