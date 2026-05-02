import api from "./index";

export interface LeaderboardResponse {
    classTitle : string
    score: number
}

export interface LeaderboardPayload {
    request : string | null
}

export interface LeaderboardResponseList {
    leaderboardResponses : LeaderboardResponse[]
    classroomTitle : string
}

export const leaderboardApi = {
    getScore: (payload: LeaderboardPayload) => api.get<LeaderboardResponseList>('/leaderboard/score', {
        params : {
            request : payload.request
        }
    }),
}