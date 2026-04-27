import { defineStore } from 'pinia'
import {
    photographerIntroNote,
    photographerTasks,
    type IntroNote,
    type PhotographerTask
} from '@/mockData/photographerData'

// Når backend er klar:
// import { gameTaskApi } from '@/api/gameTaskApi'
export const usePhotographerStore = defineStore('photographer', {
  state: () => ({
    currentTask: null as PhotographerTask | null,
    introNote: null as IntroNote | null,
    isLoading: false,
    error: null as string | null
  }),

  actions: {
    async fetchIntroNote() {
      this.error = null

      try {
        // Midlertidig mock-data
        this.introNote = photographerIntroNote

        // Senere når backend er klar:
        // this.introNote = await gameTasksApi.getPhotographerIntro()
      } catch (error) {
        console.error('Could not fetch photographer intro note', error)
        this.error = 'Kunne ikke laste introduksjonen.'
      }
    },

    async fetchTask(level: number) {
      this.isLoading = true
      this.error = null

      try {
        const fallbackTask = photographerTasks[0]!
        this.currentTask =
          photographerTasks.find((task) => task.level === level) ?? fallbackTask

        // Senere når backend er klar:
        // this.currentTask = await gameTasksApi.getPhotographerTask(level)
      } catch (error) {
        console.error('Could not fetch photographer task', error)
        this.error = 'Kunne ikke laste oppgave.'
      } finally {
        this.isLoading = false
      }
    }
  }
})