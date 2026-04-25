import { defineStore } from "pinia"
import {
  postOfficeIntroNote,
  postOfficeTasks,
  type IntroNote,
  type PostOfficeTask
} from '@/mockData/postOfficeData'

export const usePostOfficeStore = defineStore('postOffice', {
  state: () => ({
    currentTask: null as PostOfficeTask | null,
    introNote: null as IntroNote | null,
    isLoading: false,
    error: null as string | null
  }),

  actions: {
    async fetchIntroNote() {
      this.error = null

      try {
        this.introNote = postOfficeIntroNote
        // Senere når backend er klar:
        // this.introNote = await gameTasksApi.getPostOfficeIntro()
      } catch (error) {
        console.error('Could not fetch post office intro note', error)
        this.error = 'Kunne ikke laste introduksjonen.'
      }
    },

    async fetchTask(level: number) {
      this.isLoading = true
      this.error = null

      try {
        const fallbackTask = postOfficeTasks[0]!
        this.currentTask =
          postOfficeTasks.find((task) => task.level === level) ?? fallbackTask
        // this.currentTask = await gameTasksApi.getPostOfficeTask(level)
      } catch (error) {
        console.error('Could not fetch post office task', error)
        this.error = 'Kunne ikke laste oppgave.'
      } finally {
        this.isLoading = false
      }
    }
  }
})