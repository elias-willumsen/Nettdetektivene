<script setup lang="ts">
import { ref, onMounted } from "vue";
import MainLayout from "@/view/layouts/MainLayout.vue";
import { useGameStore } from "@/stores/gameStore.ts";
import GameHeader from "@/components/game/GameHeader.vue";

const gameStore = useGameStore();
const selectedArticle = ref<number | null>(null);

onMounted(async () => {
  gameStore.setSession(await gameStore.initializeSession());
});

const selectArticle = (id: number) => {
  selectedArticle.ref = id;
};
</script>

<template>
  <MainLayout>
    <GameHeader
        title="Nyhetskvartalet"
        :level="1"
        :totalLevels="3"
        color = "#64dd17"
        desc = "Analyser nyhetsartiklene og klikk på den ekte."
    />

    <div class="articles-grid">
      <div
          class="article-card"
          :class="{ selected: selectedArticle === 1 }"
          @click="selectedArticle = 1"
      >
        <div class="window-controls">
          <span class="dot"></span><span class="dot"></span><span class="dot"></span>
        </div>
        <div class="article-content">
          <h3>Doktor anbefaler!</h3>
          <p>Spis 3 små stein om dagen for å booste ditt immunforsvar. Alle leger er enige i dette.</p>
          <p class="source">-The onion</p>
        </div>
      </div>

      <div
          class="article-card"
          :class="{ selected: selectedArticle === 2 }"
          @click="selectedArticle = 2"
      >
        <div class="window-controls">
          <span class="dot"></span><span class="dot"></span><span class="dot"></span>
        </div>
        <div class="article-content">
          <h3>Omega-3 er sunt for hjernen</h3>
          <p>Omega 3 er gunstig for kropp og hode. Helsedirektoratet anbefaler å spise fet fisk flere ganger i uka.</p>
          <p class="source">-Supernytt</p>
        </div>
      </div>
    </div>
    <div class = "button-box">
      <button class = "check-button">Sjekk svar</button>
    </div>
  </MainLayout>
</template>

<style scoped>
.articles-grid {
  display: flex;
  justify-content: center;
  gap: 40px;
  padding: 20px;
}

.article-card {
  background: white;
  width: 350px;
  min-height: 400px;
  border: 4px solid #99abc0;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
  position: relative;
}

.article-card.selected {
  border-color: #64dd17;
  transform: scale(1.02);
  box-shadow: 0 0 15px rgba(100, 221, 23, 0.4);
}

.window-controls {
  background: #99abc0;
  padding: 5px;
  display: flex;
  gap: 5px;
}

.dot {
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
}

.article-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.source {
  margin-top: auto;
  font-weight: bold;
}

.check-button {
  background-color: #8ef38e;
  border: 2px solid #5b8e4b;
  padding: 10px 40px;
  border-radius: 20px;
  font-size: 1.2rem;
  font-weight: bold;
  cursor: pointer;
}

</style>