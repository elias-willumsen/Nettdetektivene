import { defineStore } from 'pinia';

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
    async fetchLevel(locationId: number, levelNumber: number) {
      this.isLoading = true;
      this.error = null;

      try {
        const response = await fetch(`http://localhost:8080/api/locations/${locationId}/level/${levelNumber}`);

        if (!response.ok) {
          throw new Error(`Server answered with status: ${response.status}`);
        }

        const data = (await response.json()) as LevelData;
        this.currentLevel = data;
      } catch (err) {
        this.error = "Could not fetch task from server.";
        console.error("Fetch error:", err);
      } finally {
        this.isLoading = false;
      }
    },
    async fetchIntroNote(locationId: number) {
      this.isLoading = true;
      this.introNote = null;

      try {
        const response = await fetch(`http://localhost:8080/api/locations/${locationId}/intro`);

        if (!response.ok) throw new Error("Could not fetch intro");

        const data = await response.json();
        this.introNote = {
          title: data.title,
          text: data.text
        };
      } catch (error) {
        console.error('Fetch error:', error);
        this.error = 'Could not load introduction.';
      } finally {
        this.isLoading = false;
      }
    }
  }
});
