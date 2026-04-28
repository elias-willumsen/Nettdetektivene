import { defineStore } from 'pinia';
import { levelApi } from '@/api/levelService'

export interface AnswerOption {
  text: string;
  isCorrect: boolean;
}

export interface ImageAuthCard {
  id: string;
  img: string;
  options: AnswerOption[];
}

export interface Article {
  articleId: number;
  title: string;
  text: string;
  img: string;
  isCorrect: boolean;
  source?: string;
}

export interface FinalBossContent {
  scenarioTitle: string;
  scenarioText: string;
  bossProgressText: string;
}

export interface SuspiciousItem {
  field: 'sender' | 'title' | 'text' | 'link';
  reason: string;
}

export interface EmailContent {
  emailId: number;
  sender: string;
  title: string;
  text: string;
  link?: string;
  isPhishing: boolean;
  suspiciousItems: SuspiciousItem[];
  options: AnswerOption[];
  explanation: string;
}

export type IntroNote = {
  title: string;
  text: string;
}

export type LevelContent = Article[] | EmailContent[] | ImageAuthCard[] | FinalBossContent;

export interface LevelData {
  level: number;
  taskType: string;
  description?: string;
  explanation: string;
  content: LevelContent;
  options?: AnswerOption[];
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
      this.isLoading = true;
      try {
        const response = await levelApi.fetchIntro(locationId);
        this.introNote = response.data;
      } catch (error) {
        this.error = "Kunne ikke hente intro.";
      } finally {
        this.isLoading = false;
      }
    },

    async fetchLevel(locationId: number, levelNumber: number) {
      this.isLoading = true;
      try {
        const response = await levelApi.fetchLevel(locationId, levelNumber);
        this.currentLevel = response.data;
      } catch (error) {
        this.error = "Kunne ikke hente nivået.";
      } finally {
        this.isLoading = false;
      }
    }
  }
});
