import { defineStore } from 'pinia';

interface Article {
  articleId: number;
  title: string;
  text: string;
  img: string;
  isCorrect: boolean;
  source?: string;
}

interface EmailContent {
  sender: string;
  title: string;
  text: string;
  link: string;
}

interface SuspiciousItem {
  field: string;
  reason: string;
}

interface LevelData {
  level: number;
  taskType: string;
  explanation: string;
  content: Article[] | EmailContent;
  suspiciousItems?: SuspiciousItem[];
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

        const data = await response.json();
        this.currentLevel = data;
        console.log("Data hentet suksessfullt:", data);

      } catch (err) {
        this.error = "Kunne ikke hente oppgaven.";
        console.error("Fetch feil:", err);
      } finally {
        this.isLoading = false;
      }
    }
  }
});