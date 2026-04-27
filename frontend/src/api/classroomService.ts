import api from './index'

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
  createdBy: string
  createdAt: string
}

export interface AddStudentPayload {
  username: string
}

export interface AddTeacherPayload {
  username: string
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

  // Add student by username
  addStudent: (classroomId: string, payload: AddStudentPayload) =>
    api.post(`/classrooms/${classroomId}/students`, payload),

  // Remove student
  removeStudent: (classroomId: string, username: string) =>
    api.delete(`/classrooms/${classroomId}/students/${username}`),

  // Add co-teacher
  addTeacher: (classroomId: string, payload: AddTeacherPayload) =>
    api.post(`/classrooms/${classroomId}/teachers`, payload),

  // Leave classroom
  leave: (classroomId: string) => api.delete(`/classrooms/${classroomId}/leave`),

  // Delete classroom
  delete: (classroomId: string) => api.delete(`/classrooms/${classroomId}`),
}
