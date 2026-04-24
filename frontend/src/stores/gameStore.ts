import { defineStore } from 'pinia'

export const useGameStore = defineStore('game', {
    state: () => ({
        sessionId: null as string | null,
    }),

    actions: {
        setSession(id: string) {
            this.sessionId = id;
            sessionStorage.setItem('sessionId', id);
        },

        async initializeSession() {
            const existingSession = sessionStorage.getItem('sessionId');

            if (existingSession) {
                this.sessionId = existingSession;
                console.log("Fant eksisterende sesjon:", this.sessionId);
                return this.sessionId;
            }

            try {
                const response = await fetch('http://localhost:8080/game/sessions');
                const data = await response.json();

                const newId = data.sessionId || data;

                this.sessionId = newId;
                sessionStorage.setItem('sessionId', newId);

                console.log(newId + " is the session id");
                return newId;
            } catch (error) {
                console.error("Kunne ikke starte sesjon", error);
                return null;
            }
        }
    }
})