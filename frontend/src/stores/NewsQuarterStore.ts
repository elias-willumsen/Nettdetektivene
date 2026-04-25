import { defineStore } from 'pinia';
import {
  newsQuarterIntroNote,
  newsQuarterTasks,
  type IntroNote,
  type NewsTask
} from '@/mockData/newsQuarterData'

export const useNewsQuarterStore = defineStore('newsQuarter', {
  state: () => ({
    currentTask: null as NewsTask | null,
    introNote: null as IntroNote | null,
    isLoading: false,
    error: null as string | null
  }),

  actions: {
    async fetchIntroNote() {
      this.error = null

      try {
        this.introNote = newsQuarterIntroNote
      //this.introNote = await gameTasksApi.getNewsQuarterIntro()
      } catch (error) {
        console.error('Could not fetch news quarter intro note', error)
        this.error = 'Kunne ikke laste introduksjonen.'
      }
    },

    async fetchTask(level: number) {
      this.isLoading = true
      this.error = null

      try {
        const fallbackTask = newsQuarterTasks[1]!
        this.currentTask = newsQuarterTasks.find((task) => task.level === level) ?? fallbackTask
        // this.currentTask = await newsTaskApi.getTask(level)
      } catch (error) {
        console.error("Could not fetch news quarter task", error);
        this.error = 'Kunne ikke laste oppgave.';
      } finally {
        this.isLoading = false;
      }
    }
  }
});

/* Når Spring Boot er klar, byttes det til dette:
      try {
        const response = await fetch("http://localhost:8080/tasks/newsQuarter");
        this.currentTask = await response.json();
      } catch (error) {
        console.error("Kunne ikke hente oppgave", error);
      } finally {
        this.isLoading = false;
      }
      */