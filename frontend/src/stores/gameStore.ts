import { defineStore } from 'pinia'
import { gameApi, type GameProgressResponse } from '@/api/gameService'

export const useGameStore = defineStore('game', {
  state: () => ({
    sessionId: null as string | null,
    progress: null as GameProgressResponse | null,
  }),

  actions: {
    async loadProgress() {
      const response = await gameApi.getProgress()
      this.progress = response.data
      this.sessionId = response.data.sessionId
      sessionStorage.setItem('sessionId', response.data.sessionId)
      return response.data
    },

    getStopPoint(stopPointIndex: number) {
      return this.progress?.stopPoints.find(
        (stop) => stop.stopPointIndex === stopPointIndex,
      ) ?? null
    },

    isStopPointCompleted(stopPointIndex: number) {
      return this.getStopPoint(stopPointIndex)?.completed ?? false
    },

    getCurrentTaskNumber(stopPointIndex: number, fallback = 1) {
      const stopPoint = this.getStopPoint(stopPointIndex)

      if (!stopPoint) return fallback

      const nextTask = stopPoint.tasks.find(
        (task) => task.unlocked && !task.completed,
      )

      return nextTask?.taskNumber ?? fallback
    },

    async submitTask(stopPointIndex: number, taskNumber: number, correct: boolean) {
      const response = await gameApi.submitTask({
        stopPointIndex,
        taskNumber,
        correct,
        feedbackKey: null,
      })

      this.progress = response.data.progress
      this.sessionId = response.data.progress.sessionId
      sessionStorage.setItem('sessionId', response.data.progress.sessionId)

      return response.data
    },
  },
})
