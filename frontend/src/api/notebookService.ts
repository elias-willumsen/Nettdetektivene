import api from './index'

export interface OfficialNoteResponse {
  id: string
  taskProgress: string
  stopPoint: string
  stopTitle: string
  title: string
  content: string
}

export interface PrivateNoteResponse {
  id: string
  username: string
  stopPoint: string
  stopTitle: string
  title: string
  content: string
}

export interface PrivateNoteRequest {
  content: string
}

export interface StopResponse {
  id: string
  name: string
}

export const notebookApi = {
  getStops: () => api.get<StopResponse[]>('/notebook/me/stops'),

  getOfficialNotes: () => api.get<OfficialNoteResponse[]>('/notebook/me/official-notes'),

  getPrivateNotes: () => api.get<PrivateNoteResponse[]>('/notebook/me/private-notes'),

  getPrivateNotesForStop: (stopPointId: string) =>
    api.get<PrivateNoteResponse[]>(`/notebook/me/private-notes/${stopPointId}`),

  createPrivateNote: (stopPointId: string, payload: PrivateNoteRequest) =>
    api.post<PrivateNoteResponse>(`/notebook/me/private-notes/${stopPointId}`, payload),

  updatePrivateNote: (noteId: string, payload: PrivateNoteRequest) =>
    api.put<PrivateNoteResponse>(`/notebook/me/private-notes/${noteId}`, payload),

  deletePrivateNote: (noteId: string) =>
    api.delete(`/notebook/me/private-notes/${noteId}`),

  getStudentPrivateNotes: (username: string) =>
    api.get<PrivateNoteResponse[]>(`/notebook/students/${username}/private-notes`),
}
