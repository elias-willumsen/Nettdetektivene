import { defineStore } from 'pinia'
import { levelApi } from '@/api/levelService'

export interface AnswerOption {
  text: string
  isCorrect: boolean
}

export interface SuspiciousItem {
  field: 'sender' | 'title' | 'text' | 'link'
  reason: string
}

export interface Article {
  articleId: number
  title: string
  text: string
  img: string
  isCorrect: boolean
  source?: string
}

export interface EmailContent {
  emailId: number
  sender: string
  title: string
  text: string
  link?: string
  isPhishing: boolean
  suspiciousItems: SuspiciousItem[]
  options: AnswerOption[]
  explanation: string
}

export interface ImageAuthCard {
  id: string
  img: string
  options: AnswerOption[]
}

export interface MiniChallengeOption {
  text: string
  isCorrect: boolean
}

export interface EmailMiniChallengeContent {
  sender: string
  subject: string
  body: string
  imageUrl?: string
  linkText?: string
}

export interface LinkMiniChallengeContent {
  linkText: string
}

export interface ImageMiniChallengeContent {
  imageUrl: string
  caption: string
}

export type MiniChallengeContent =
    | EmailMiniChallengeContent
    | LinkMiniChallengeContent
    | ImageMiniChallengeContent

export interface MiniChallenge {
  type: string
  title: string
  question: string
  content: MiniChallengeContent
  options: MiniChallengeOption[]
  explanation: string
}

export interface FinalQuestion {
  question: string
  options: MiniChallengeOption[]
}

export interface FinalBossMultiContent {
  scenarioTitle: string
  scenarioText: string
  bossProgressText: string
  introTitle: string
  introText: string
  miniChallenges: MiniChallenge[]
  finalQuestion: FinalQuestion
  successTitle: string
  successSubtitle: string
  successMainText: string
  errorTitle: string
  errorSubtitle: string
  errorTipText: string
  noteText: string
  notebookTip: string
}

export interface FinalBossContent {
  scenarioTitle: string
  scenarioText: string
  bossProgressText: string
}

export type LevelContent =
    | Article[]
    | EmailContent[]
    | ImageAuthCard[]
    | FinalBossContent
    | FinalBossMultiContent
    | any[]

export interface IntroNote {
  title: string
  text: string
  img?: string
}

export interface LevelData {
  level: number
  taskType: string
  description?: string
  explanation: string
  content: LevelContent
  options?: AnswerOption[]
}

export const useLevelStore = defineStore('levelStore', {
  state: () => ({
    currentLevel: null as LevelData | null,
    introNote: null as IntroNote | null,
    isLoading: false,
    error: null as string | null,
  }),

  actions: {
    async fetchIntroNote(locationId: number) {
      this.isLoading = true
      this.error = null
      try {
        const response = await levelApi.fetchIntro(locationId)
        this.introNote = response.data
      } catch (err: any) {
        this.error = 'Kunne ikke hente intro.'
        console.error(err)
      } finally {
        this.isLoading = false
      }
    },

    async fetchLevel(locationId: number, levelNumber: number) {
      this.isLoading = true
      this.error = null
      this.currentLevel = null
      try {
        const response = await levelApi.fetchLevel(locationId, levelNumber)
        this.currentLevel = response.data
      } catch (err: any) {
        this.error = 'Kunne ikke hente nivået.'
        console.error(err)
      } finally {
        this.isLoading = false
      }
    },
  },
})