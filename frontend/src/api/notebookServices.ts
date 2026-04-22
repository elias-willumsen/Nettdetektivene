import api from './index'

export interface OfficialNoteResponse {
    id: number,
    levelId: number,
    stopId: number,
    stopTitle: string,
    title: string,
    content: string
}

export interface PrivateNoteResponse {
    id: number | null
    userId: string,
    stopId: number,
    title: string,
    content: string
}

export interface UpdatePrivateNoteRequest {
    title: string,
    content: string
}

export const notebookApi = {
    async getOfficialNotes(username: string): Promise<OfficialNoteResponse[]> {
        const response = await api.get<OfficialNoteResponse[]>(`/notebook/${username}/official-notes`)
        return response.data
    },

    async getPrivateNoteForStop(
        username: string,
        stopId: number
    ): Promise<PrivateNoteResponse> {
        const response = await api.get<PrivateNoteResponse>(`/notebook/${username}/private-notes/${stopId}`)
        return response.data
    },

    async savePrivateNote(
        username: string,
        stopId: number,
        payload: UpdatePrivateNoteRequest
    ): Promise<PrivateNoteResponse> {
        const response = await api.put<PrivateNoteResponse>(
            `/notebook/${username}/private-notes/${stopId}`,
            payload
        )
        return response.data
    }
}
