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
    async fetchTask(level: number) {
      this.isLoading = true;

      const mockData: Record<number, any> = {
        1: {
          description: "Finn den ekte artikkelen (Nivå 1)!",
          newsCollection: [
            {
              title: "Stein-dietten fungerer",
              text: "En ny studie viser at småstein kan gi deg superkrefter...",
              source: "The Onion",
              explaination: "Dette er satire fra The Onion",
              real: false
            },
            {
              title: "Laks er sunt",
              text: "Helsedirektoratet bekrefter at fet fisk er bra for hjernen...",
              source: "Supernytt",
              explaination: "Dette er en offisiell anbefaling",
              real: true
            }
          ]
        },
        2: {
          description: "Hvilken nyhet er faktisk sann? (Nivå 2)",
          newsCollection: [
            {
              title: "Månen er laget av ost",
              text: "Nye bilder fra NASA bekrefter at kjernen består av Jarlsberg.",
              source: "SpaceNews",
              explaination: "Astronomi fungerer ikke slik.",
              real: false
            },
            {
              title: "Hunder kan lære 100 ord",
              text: "Forskere har funnet ut at Border Collier kan forstå over hundre menneskeord.",
              source: "Vitenskap.no",
              explaination: "Dette er vitenskapelig bevist.",
              real: true
            }
          ]
        },
        3: {
          description: "Ekspert-nivå: Se etter kildekritikk!",
          newsCollection: [
            {
              title: "Sjokolade gjør deg usynlig",
              text: "Spiser du nok mørk sjokolade vil lyset bøye seg rundt deg.",
              source: "FakeFacts",
              explaination: "Sjokolade er godt, men gir ikke superkrefter.",
              real: false
            },
            {
              title: "Norge vant Melodi Grand Prix",
              text: "Etter en spennende avstemning stakk Norge av med seieren.",
              source: "NRK",
              explaination: "Dette har skjedd flere ganger i historien.",
              real: true
            }
          ]
        }
      };
      this.currentTask = mockData[level] || mockData[1];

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