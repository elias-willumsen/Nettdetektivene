import { defineStore } from 'pinia'

export interface HelpContent {
  title: string
  text: string
  img?: string
  buttonColor?: string
  backgroundColor?: string
  textColor?: string
  buttonText?: string
}

export const useHelpStore = defineStore('helpStore', {
  state: () => ({
    isVisible: false,
    content: null as HelpContent | null,
  }),

  actions: {
    setHelpContent(content: HelpContent) {
      this.content = content
    },

    openHelp() {
      if (this.content) {
        this.isVisible = true
      }
    },

    closeHelp() {
      this.isVisible = false
    },

    clearHelpContent() {
      this.content = null
      this.isVisible = false
    },
  },
})