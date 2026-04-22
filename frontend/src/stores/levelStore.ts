import { defineStore } from 'pinia';

interface NewsArticle {
  title: string;
  text: string;
  image: string;
  source: string;
  explaination: string;
  real: boolean;
}

interface NewsTask {
  description: string;
  newsCollection: NewsArticle[];
}

export const useLevelStore = defineStore('task', {
  state: () => ({
    currentTask: null as NewsTask | null,
    isLoading: false
  }),
  actions: {
    async fetchTask() {
      this.isLoading = true;

      this.currentTask = {
        description: "Finn den ekte artikkelen!",
        newsCollection: [
          {
            title: "Stein-dietten fungerer",
            text: "En ny studie viser at småstein kan gi deg superkrefter...",
            image: "assets/tasks/news/image1.png",
            source:"The onion",
            explaination: "Dette er satire fra The Onion",
            real: false
          },
          {
            title: "Laks er sunt",
            text: "Helsedirektoratet bekrefter at fet fisk er bra for hjernen...",
            image: "assets/tasks/news/image2.png",
            source: "Supernytt",
            explaination: "Dette er en offisiell anbefaling",
            real: true
          }
        ]
      };

      this.isLoading = false;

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
    }
  }
});