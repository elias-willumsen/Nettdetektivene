import api from './index'

export interface GetStopsResponse {
  title: string
  assetUrl: string
  locked: boolean
}

export interface GetStopsItem {
  title: string
  image: string
  locked: boolean
}

export interface GetStopsPayload {
  username: string
}

export const stopApi = {
  getAvailableStops: (payload: GetStopsPayload) =>
    api.post<GetStopsResponse[]>('/stop/available', payload),
}
