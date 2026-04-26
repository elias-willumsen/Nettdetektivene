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

export interface EmailContent {
  sender: string;
  title: string;
  text: string;
  link: string;
}

export type LevelContent = Article[] | EmailContent | ImageAuthCard[];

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
    isLoading: false,
    error: null as string | null
  }),

  actions: {
    async fetchLevel(locationId: number, levelNumber: number) {
      this.isLoading = true;
      this.error = null;

      try {
        const response = await fetch(`http://localhost:8080/api/locations/${locationId}/level/${levelNumber}`);

        if (!response.ok) {
          throw new Error(`Server svarte med status: ${response.status}`);
        }

        const data = (await response.json()) as LevelData;
        this.currentLevel = data;
      } catch (err) {
        this.error = "Kunne ikke hente oppgaven fra serveren.";
        console.error("Fetch feil:", err);
      } finally {
        this.isLoading = false;
      }
    }
  }
});